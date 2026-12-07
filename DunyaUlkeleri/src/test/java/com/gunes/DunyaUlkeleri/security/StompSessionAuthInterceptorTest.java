package com.gunes.DunyaUlkeleri.security;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayerType;
import com.gunes.DunyaUlkeleri.entity.DuelGameSession;
import com.gunes.DunyaUlkeleri.entity.DuelPlayer;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.repository.DuelSessionStore;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.impl.SocialAccessService;

class StompSessionAuthInterceptorTest {

    @Test
    void authenticatedClientCannotSubscribeToAllRoomsOrForgeBrokerBroadcasts() {
        JwtUtil jwt = new JwtUtil();
        ReflectionTestUtils.setField(jwt, "secret", "12345678901234567890123456789012");
        UserRepository users = mock(UserRepository.class);
        when(users.findActiveTokenIdByUsername("alice")).thenReturn(Optional.of("active"));
        User alice = new User(); alice.setVerified(true);
        when(users.findByUsername("alice")).thenReturn(Optional.of(alice));
        var interceptor = new StompSessionAuthInterceptor(jwt, users, new SocialAccessService(users),
                new RoomAccessService(mock(DuelSessionStore.class), mock(ConquestSessionStore.class), mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        var attributes = new HashMap<String, Object>();
        attributes.put("activeJwt", jwt.generateToken("alice", "active"));
        for (var command : java.util.List.of(StompCommand.SUBSCRIBE, StompCommand.SEND)) {
            var accessor = StompHeaderAccessor.create(command);
            accessor.setSessionAttributes(attributes);
            accessor.setDestination(command == StompCommand.SUBSCRIBE ? "/topic/**" : "/topic/conquest/victim");
            Message<?> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
            assertThrows(AccessDeniedException.class, () -> interceptor.preSend(message, mock(MessageChannel.class)));
        }
    }

    @Test
    void newLoginInvalidatesExistingWebSocketMessages() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");
        String token = jwtUtil.generateToken("test-user", "old-session");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findActiveTokenIdByUsername("test-user"))
                .thenReturn(Optional.of("old-session"), Optional.of("new-session"));
        StompSessionAuthInterceptor interceptor = new StompSessionAuthInterceptor(jwtUtil,
                repository,
                new SocialAccessService(repository),
                new RoomAccessService(mock(DuelSessionStore.class), mock(ConquestSessionStore.class), mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        MessageChannel channel = mock(MessageChannel.class);
        var attributes = new HashMap<String, Object>();

        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.setSessionAttributes(attributes);
        connect.addNativeHeader("Authorization", "Bearer " + token);
        Message<?> connectMessage = MessageBuilder.createMessage(new byte[0], connect.getMessageHeaders());
        interceptor.preSend(connectMessage, channel);

        StompHeaderAccessor send = StompHeaderAccessor.create(StompCommand.SEND);
        send.setSessionAttributes(attributes);
        Message<?> sendMessage = MessageBuilder.createMessage(new byte[0], send.getMessageHeaders());
        assertThrows(AccessDeniedException.class, () -> interceptor.preSend(sendMessage, channel));
    }

    @Test
    void unauthenticatedConnectAndLegacySessionMessagesAreRejected() {
        StompSessionAuthInterceptor interceptor = new StompSessionAuthInterceptor(mock(JwtUtil.class),
                mock(UserRepository.class),
                new SocialAccessService(mock(UserRepository.class)),
                new RoomAccessService(mock(DuelSessionStore.class), mock(ConquestSessionStore.class), mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        MessageChannel channel = mock(MessageChannel.class);
        var attributes = new HashMap<String, Object>();
        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.setSessionAttributes(attributes);
        Message<?> connectMessage = MessageBuilder.createMessage(new byte[0], connect.getMessageHeaders());
        assertThrows(AccessDeniedException.class, () -> interceptor.preSend(connectMessage, channel));
        attributes.put("legacyClient", true);

        StompHeaderAccessor send = StompHeaderAccessor.create(StompCommand.SEND);
        send.setSessionAttributes(attributes);
        Message<?> sendMessage = MessageBuilder.createMessage(new byte[0], send.getMessageHeaders());
        assertThrows(AccessDeniedException.class, () -> interceptor.preSend(sendMessage, channel));
    }

    @Test
    void oldClientWithoutAuthorizationIsRejectedAfterGracePeriod() {
        StompSessionAuthInterceptor interceptor = new StompSessionAuthInterceptor(mock(JwtUtil.class),
                mock(UserRepository.class),
                new SocialAccessService(mock(UserRepository.class)),
                new RoomAccessService(mock(DuelSessionStore.class), mock(ConquestSessionStore.class), mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.setSessionAttributes(new HashMap<>());
        Message<?> message = MessageBuilder.createMessage(new byte[0], connect.getMessageHeaders());

        assertThrows(AccessDeniedException.class,
                () -> interceptor.preSend(message, mock(MessageChannel.class)));
    }

    @Test
    void authenticatedPlayerCannotSendAsAnotherPlayerOrSubscribeToTheirRoom() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");
        String token = jwtUtil.generateToken("alice", "active-session");
        UserRepository users = mock(UserRepository.class);
        when(users.findActiveTokenIdByUsername("alice")).thenReturn(Optional.of("active-session"));
        User adult = new User();
        adult.setUsername("alice");
        adult.setVerified(true);
        when(users.findByUsername("alice")).thenReturn(Optional.of(adult));
        ConquestSessionStore sessions = mock(ConquestSessionStore.class);
        ConquestGameSession room = new ConquestGameSession();
        room.addPlayer(new ConquestPlayer("bob-id", "bob", "#000000",
                ConquestPlayerType.HUMAN, 0, 0, 3, true, false));
        when(sessions.requireById("room-id")).thenReturn(room);
        StompSessionAuthInterceptor interceptor = new StompSessionAuthInterceptor(jwtUtil,
                users,
                new SocialAccessService(users),
                new RoomAccessService(mock(DuelSessionStore.class), sessions, mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        MessageChannel channel = mock(MessageChannel.class);
        var attributes = new HashMap<String, Object>();
        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.setSessionAttributes(attributes);
        connect.addNativeHeader("Authorization", "Bearer " + token);
        interceptor.preSend(MessageBuilder.createMessage(new byte[0], connect.getMessageHeaders()), channel);

        StompHeaderAccessor send = StompHeaderAccessor.create(StompCommand.SEND);
        send.setSessionAttributes(attributes);
        send.setDestination("/app/conquest.answer");
        Message<?> forgedAnswer = MessageBuilder.createMessage(
                "{\"sessionId\":\"room-id\",\"playerId\":\"bob-id\"}".getBytes(), send.getMessageHeaders());
        assertThrows(AccessDeniedException.class, () -> interceptor.preSend(forgedAnswer, channel));

        StompHeaderAccessor subscribe = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        subscribe.setSessionAttributes(attributes);
        subscribe.setDestination("/topic/conquest/room-id");
        Message<?> forgedSubscription = MessageBuilder.createMessage(new byte[0], subscribe.getMessageHeaders());
        assertThrows(AccessDeniedException.class, () -> interceptor.preSend(forgedSubscription, channel));
    }

    @Test
    void authenticatedPlayerCanSendAndSubscribeToOwnRooms() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");
        String token = jwtUtil.generateToken("alice", "active-session");
        UserRepository users = mock(UserRepository.class);
        when(users.findActiveTokenIdByUsername("alice")).thenReturn(Optional.of("active-session"));
        User adult = new User();
        adult.setUsername("alice");
        adult.setVerified(true);
        when(users.findByUsername("alice")).thenReturn(Optional.of(adult));
        ConquestSessionStore conquest = mock(ConquestSessionStore.class);
        ConquestGameSession conquestRoom = new ConquestGameSession();
        conquestRoom.addPlayer(new ConquestPlayer("alice-id", "alice", "#000000",
                ConquestPlayerType.HUMAN, 0, 0, 3, true, false));
        when(conquest.requireById("conquest-room")).thenReturn(conquestRoom);
        DuelSessionStore duel = mock(DuelSessionStore.class);
        DuelGameSession duelRoom = new DuelGameSession();
        duelRoom.addPlayer(new DuelPlayer("duel-alice", "alice", 0, true));
        when(duel.requireById("duel-room")).thenReturn(duelRoom);
        StompSessionAuthInterceptor interceptor = new StompSessionAuthInterceptor(jwtUtil,
                users,
                new SocialAccessService(users),
                new RoomAccessService(duel, conquest, mock(org.springframework.jdbc.core.JdbcTemplate.class)),
                new ObjectMapper());
        MessageChannel channel = mock(MessageChannel.class);
        var attributes = new HashMap<String, Object>();
        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.setSessionAttributes(attributes);
        connect.addNativeHeader("Authorization", "Bearer " + token);
        interceptor.preSend(MessageBuilder.createMessage(new byte[0], connect.getMessageHeaders()), channel);

        StompHeaderAccessor send = StompHeaderAccessor.create(StompCommand.SEND);
        send.setSessionAttributes(attributes);
        send.setDestination("/app/conquest.answer");
        interceptor.preSend(MessageBuilder.createMessage(
                "{\"sessionId\":\"conquest-room\",\"playerId\":\"alice-id\"}".getBytes(),
                send.getMessageHeaders()), channel);
        StompHeaderAccessor subscribe = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        subscribe.setSessionAttributes(attributes);
        subscribe.setDestination("/topic/duel/duel-room/errors");
        interceptor.preSend(MessageBuilder.createMessage(new byte[0], subscribe.getMessageHeaders()), channel);
    }
}
