package com.gunes.DunyaUlkeleri.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.gunes.DunyaUlkeleri.dto.request.CreateConquestSessionRequest;
import com.gunes.DunyaUlkeleri.dto.request.JoinConquestSessionRequest;
import com.gunes.DunyaUlkeleri.dto.request.StartConquestGameRequest;
import com.gunes.DunyaUlkeleri.dto.response.ConquestSessionStateDto;
import com.gunes.DunyaUlkeleri.dto.response.CreateConquestSessionResponse;
import com.gunes.DunyaUlkeleri.dto.response.JoinConquestSessionResponse;
import com.gunes.DunyaUlkeleri.service.ConquestGameService;
import com.gunes.DunyaUlkeleri.service.impl.SocialAccessService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/conquest")
@RequiredArgsConstructor
public class ConquestRestController {

    private final ConquestGameService conquestGameService;
    private final SimpMessagingTemplate messagingTemplate;
    private final SocialAccessService socialAccess;
    private final com.gunes.DunyaUlkeleri.security.RoomAccessService roomAccess;

    // Oda oluşturma
    @PostMapping("/sessions")
    public ResponseEntity<CreateConquestSessionResponse> createSession(
            @RequestBody CreateConquestSessionRequest request,
            Authentication authentication
    ) {
        socialAccess.requireAllowed(authentication.getName());
        if (request == null) {
            request = new CreateConquestSessionRequest();
        }
        if (authentication != null) {
            request.setUsername(authentication.getName());
        }
        final CreateConquestSessionResponse response = conquestGameService.createSession(request);
        publishState(response.getSessionId());
        return ResponseEntity.ok(response);
    }

    // Odaya katılma
    @PostMapping("/sessions/{roomCode}/join")
    public ResponseEntity<JoinConquestSessionResponse> joinSession(
            @PathVariable String roomCode,
            @RequestBody JoinConquestSessionRequest request,
            Authentication authentication
    ) {
        socialAccess.requireAllowed(authentication.getName());
        if (request == null) {
            request = new JoinConquestSessionRequest();
        }
        if (authentication != null) {
            request.setUsername(authentication.getName());
        }
        final JoinConquestSessionResponse response = conquestGameService.joinSession(roomCode, request);
        publishState(response.getSessionId());
        return ResponseEntity.ok(response);
    }

    // Hızlı oyun (matchmaking)
    @PostMapping("/quick-match")
    public ResponseEntity<CreateConquestSessionResponse> quickMatch(
            @RequestBody CreateConquestSessionRequest request,
            Authentication authentication
    ) {
        socialAccess.requireAllowed(authentication.getName());
        if (request == null) {
            request = new CreateConquestSessionRequest();
        }
        if (authentication != null) {
            request.setUsername(authentication.getName());
        }
        final CreateConquestSessionResponse response = conquestGameService.quickMatch(request);
        publishState(response.getSessionId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sessions/{sessionId}/leave")
    public ResponseEntity<Void> leaveSession(
            @PathVariable String sessionId,
            @RequestBody StartConquestGameRequest request, Authentication authentication
    ) {
        if (request == null) {
            request = new StartConquestGameRequest();
        }
        request.setSessionId(sessionId);
        roomAccess.requirePlayer("conquest", sessionId, request.getPlayerId(), authentication.getName());
        final ConquestSessionStateDto state = conquestGameService.leaveSession(request);
        if (state != null && state.getSessionId() != null) {
            messagingTemplate.convertAndSend("/topic/conquest/" + state.getSessionId(), state);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sessions/{sessionId}/pause")
    public ResponseEntity<ConquestSessionStateDto> pauseSession(
            @PathVariable String sessionId,
            @RequestBody StartConquestGameRequest request,
            Authentication authentication
    ) {
        socialAccess.requireAllowed(authentication.getName());
        final StartConquestGameRequest effective = request == null ? new StartConquestGameRequest() : request;
        effective.setSessionId(sessionId);
        roomAccess.requirePermission("conquest", sessionId, effective.getPlayerId(), authentication.getName(),
                com.gunes.DunyaUlkeleri.security.RoomPermission.PAUSE);
        final ConquestSessionStateDto state = conquestGameService.pauseGame(effective);
        messagingTemplate.convertAndSend("/topic/conquest/" + state.getSessionId(), state);
        return ResponseEntity.ok(state);
    }

    @PostMapping("/sessions/{sessionId}/resume")
    public ResponseEntity<ConquestSessionStateDto> resumeSession(
            @PathVariable String sessionId,
            @RequestBody StartConquestGameRequest request,
            Authentication authentication
    ) {
        socialAccess.requireAllowed(authentication.getName());
        final StartConquestGameRequest effective = request == null ? new StartConquestGameRequest() : request;
        effective.setSessionId(sessionId);
        roomAccess.requirePermission("conquest", sessionId, effective.getPlayerId(), authentication.getName(),
                com.gunes.DunyaUlkeleri.security.RoomPermission.RESUME);
        final ConquestSessionStateDto state = conquestGameService.resumeGame(effective);
        messagingTemplate.convertAndSend("/topic/conquest/" + state.getSessionId(), state);
        return ResponseEntity.ok(state);
    }

    @GetMapping("/sessions/{sessionId}/access")
    public com.gunes.DunyaUlkeleri.security.RoomAccessService.Access getAccess(
            @PathVariable String sessionId, Authentication authentication) {
        socialAccess.requireAllowed(authentication.getName());
        return roomAccess.access("conquest", sessionId, authentication.getName());
    }

    // Mevcut state
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ConquestSessionStateDto> getSessionState(
            @PathVariable String sessionId, Authentication authentication) {
        socialAccess.requireAllowed(authentication.getName());
        roomAccess.require("conquest", sessionId, null, authentication.getName());
        return ResponseEntity.ok(conquestGameService.getSessionState(sessionId));
    }

    private void publishState(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return;
        final ConquestSessionStateDto state = conquestGameService.getSessionState(sessionId);
        messagingTemplate.convertAndSend("/topic/conquest/" + sessionId, state);
    }
}

