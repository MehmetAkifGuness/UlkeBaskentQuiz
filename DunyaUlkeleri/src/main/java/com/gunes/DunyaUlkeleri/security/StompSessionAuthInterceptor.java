// Development prompts: docs/pdd/README.md.
// PDD-06
package com.gunes.DunyaUlkeleri.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private static final Pattern ROOM_TOPIC = Pattern.compile(
            "^/topic/(conquest|duel)/([A-Za-z0-9_-]+)(?:/errors)?$");

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final SocialAccessService socialAccessService;
    private final RoomAccessService roomAccess;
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
            token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
        } else {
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
            if (!topic.matches()) {
                throw new AccessDeniedException("Bu yayın kanalına abonelik izni yok.");
            }
            requireRoomPlayer(topic.group(1), topic.group(2), null, username);
            return;
        }
        if (command != StompCommand.SEND) return;
        String game = destination.startsWith("/app/conquest.") ? "conquest"
                : destination.startsWith("/app/duel.") ? "duel" : null;
        if (game == null) throw new AccessDeniedException("Yalnızca oyun işlemleri gönderilebilir.");
        try {
            JsonNode request = objectMapper.readTree((byte[]) payload);
            if (request == null) throw new AccessDeniedException("Oyun isteği boş olamaz.");
            requireRoomPlayer(game, request.path("sessionId").asText(null),
                    request.path("playerId").asText(null), username);
            RoomPermission permission = switch (destination.substring(destination.lastIndexOf('.') + 1)) {
                case "start" -> RoomPermission.START;
                case "answer" -> RoomPermission.ANSWER;
                case "ready" -> RoomPermission.READY;
                case "leave" -> RoomPermission.LEAVE;
                case "state" -> RoomPermission.READ_STATE;
                default -> throw new AccessDeniedException("Bilinmeyen oyun işlemi.");
            };
            if (permission != RoomPermission.READ_STATE) {
                roomAccess.requirePermission(game, request.path("sessionId").asText(null),
                        request.path("playerId").asText(null), username, permission);
            }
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
        roomAccess.require(game, sessionId, playerId, username);
    }
}
