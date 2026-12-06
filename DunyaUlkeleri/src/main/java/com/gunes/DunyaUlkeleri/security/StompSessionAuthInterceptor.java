package com.gunes.DunyaUlkeleri.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.DuelPlayer;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.repository.DuelSessionStore;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.impl.SocialAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class StompSessionAuthInterceptor implements ChannelInterceptor {
    private static final String SESSION_TOKEN_KEY = "activeJwt";
    private static final String LEGACY_SESSION_KEY = "legacyClient";
    private static final Pattern ROOM_TOPIC = Pattern.compile(
            "^/topic/(conquest|duel)/([^/]+)(?:/errors)?$");

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final SocialAccessService socialAccessService;
    private final LegacyClientSupport legacyClientSupport;
    private final ConquestSessionStore conquestSessionStore;
    private final DuelSessionStore duelSessionStore;
    private final ObjectMapper objectMapper;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        StompCommand command = accessor.getCommand();
        if (command == null || command == StompCommand.DISCONNECT) return message;

        Map<String, Object> attributes = accessor.getSessionAttributes();
        if (attributes == null) throw new AccessDeniedException("WebSocket oturumu bulunamadı.");

        String token;
        if (command == StompCommand.CONNECT) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null && legacyClientSupport.isActive()) {
                attributes.put(LEGACY_SESSION_KEY, true);
                return message;
            }
            attributes.remove(LEGACY_SESSION_KEY);
            token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
        } else {
            if (Boolean.TRUE.equals(attributes.get(LEGACY_SESSION_KEY))
                    && legacyClientSupport.isActive()) {
                return message;
            }
            token = (String) attributes.get(SESSION_TOKEN_KEY);
        }

        if (token == null || token.isBlank()) {
            throw new AccessDeniedException("WebSocket erişim anahtarı bulunamadı.");
        }

        try {
            String username = jwtUtil.extractUsername(token);
            String tokenId = jwtUtil.extractTokenId(token);
            boolean active = tokenId != null && userRepository.findActiveTokenIdByUsername(username)
                    .filter(tokenId::equals).isPresent();
            if (!active || !jwtUtil.validateToken(token, username)) {
                throw new AccessDeniedException("WebSocket oturumu geçersiz.");
            }
            if (command == StompCommand.CONNECT) {
                attributes.put(SESSION_TOKEN_KEY, token);
            }
            if (command == StompCommand.SUBSCRIBE
                    || (command == StompCommand.SEND
                    && (accessor.getDestination() == null
                    || !accessor.getDestination().endsWith(".leave")))) {
                socialAccessService.requireAllowed(username);
            }
            authorizeRoomAccess(command, accessor.getDestination(), message.getPayload(), username);
            accessor.setUser(new UsernamePasswordAuthenticationToken(username, null, List.of()));
            return message;
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AccessDeniedException("WebSocket oturumu geçersiz.", e);
        }
    }

    private void authorizeRoomAccess(StompCommand command, String destination,
                                     Object payload, String username) {
        if (destination == null) return;
        if (command == StompCommand.SUBSCRIBE) {
            Matcher topic = ROOM_TOPIC.matcher(destination);
            if (topic.matches()) {
                requireRoomPlayer(topic.group(1), topic.group(2), null, username);
            }
            return;
        }
        if (command != StompCommand.SEND) return;
        String game = destination.startsWith("/app/conquest.") ? "conquest"
                : destination.startsWith("/app/duel.") ? "duel" : null;
        if (game == null) return;
        try {
            JsonNode request = objectMapper.readTree((byte[]) payload);
            if (request == null) throw new AccessDeniedException("Oyun isteği boş olamaz.");
            requireRoomPlayer(game, request.path("sessionId").asText(null),
                    request.path("playerId").asText(null), username);
        } catch (AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            throw new AccessDeniedException("Oyun isteği geçersiz.", e);
        }
    }

    private void requireRoomPlayer(String game, String sessionId, String playerId,
                                   String username) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new AccessDeniedException("Oyun oturumu bulunamadı.");
        }
        try {
            boolean allowed;
            if ("conquest".equals(game)) {
                var session = conquestSessionStore.requireById(sessionId);
                if (playerId == null) {
                    allowed = session.getPlayers().stream().anyMatch(player ->
                            player != null && username.equalsIgnoreCase(player.getUsername()));
                } else {
                    ConquestPlayer player = session.getPlayer(playerId);
                    allowed = player != null && username.equalsIgnoreCase(player.getUsername());
                }
            } else {
                var session = duelSessionStore.requireById(sessionId);
                if (playerId == null) {
                    allowed = session.getPlayers().stream().anyMatch(player ->
                            player != null && username.equalsIgnoreCase(player.getUsername()));
                } else {
                    DuelPlayer player = session.getPlayer(playerId);
                    allowed = player != null && username.equalsIgnoreCase(player.getUsername());
                }
            }
            if (!allowed) throw new AccessDeniedException("Bu oyun odasına erişim izni yok.");
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AccessDeniedException("Oyun oturumu bulunamadı.", e);
        }
    }
}
