package com.gunes.DunyaUlkeleri.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gunes.DunyaUlkeleri.dto.request.JoinConquestSessionRequest;
import com.gunes.DunyaUlkeleri.dto.response.JoinConquestSessionResponse;
import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestGameStatus;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayerType;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.util.exception.AppException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConquestJoinService {

    private static final Logger log = LoggerFactory.getLogger(ConquestJoinService.class);
    private static final int INITIAL_LIVES = 3;

    private final ConquestSessionStore sessionStore;

    public JoinConquestSessionResponse joinSession(String roomCode, JoinConquestSessionRequest request) {
        final String normalizedRoomCode = safeTrim(roomCode);
        if (normalizedRoomCode == null || normalizedRoomCode.isBlank()) {
            throw AppException.badRequest("ROOM_CODE_REQUIRED", "Oda kodu boş olamaz.");
        }

        final ConquestGameSession session = sessionStore.requireByRoomCode(normalizedRoomCode);
        final String username = safeTrim(request == null ? null : request.getUsername());

        if (username == null || username.isBlank()) {
            throw AppException.badRequest("USERNAME_REQUIRED", "Kullanıcı adı boş olamaz.");
        }

        final String playerId = UUID.randomUUID().toString();
        final ConquestPlayer player = new ConquestPlayer(
                playerId,
                username,
                null,
                ConquestPlayerType.HUMAN,
                0,
                0,
                INITIAL_LIVES,
                true,
                false
        );

        synchronized (session) {
            if (session.isQuickMatch()) {
                throw AppException.conflict(
                        "ROOM_NOT_JOINABLE",
                        "Bu oda hızlı oyun odasıdır. Odaya katılamazsınız."
                );
            }
            if (session.getStatus() == ConquestGameStatus.FINISHED) {
                throw AppException.conflict("ROOM_FINISHED", "Oda kapandı. Lütfen yeni bir oda oluşturun.");
            }
            if (session.getStatus() != ConquestGameStatus.WAITING) {
                throw AppException.conflict("ROOM_ALREADY_STARTED", "Oyun başladı. Odaya katılamazsınız.");
            }

            final boolean alreadyInRoom = Optional.ofNullable(session.getPlayers())
                    .orElseGet(List::of)
                    .stream()
                    .anyMatch(p -> p != null && p.getUsername() != null && p.getUsername().equalsIgnoreCase(username));
            if (alreadyInRoom) {
                throw AppException.conflict("ALREADY_IN_ROOM", "Bu odada zaten varsınız.");
            }

            final int currentSize = Optional.ofNullable(session.getPlayers()).orElseGet(List::of).size();
            if (currentSize >= 2) {
                throw AppException.conflict("ROOM_FULL", "Oda dolu.");
            }
            player.setColorHex(currentSize == 0
                    ? ConquestPlayerColors.randomFirst()
                    : ConquestPlayerColors.opponentOf(session.getPlayers().get(0).getColorHex()));
            session.addPlayer(player);
            session.touch();
            sessionStore.save(session);
        }

        log.info(
                "Player joined: sessionId={}, roomCode={}, playerId={}, username={}",
                session.getSessionId(),
                session.getRoomCode(),
                playerId,
                username
        );

        return new JoinConquestSessionResponse(session.getSessionId(), session.getRoomCode(), playerId);
    }

    private static String safeTrim(String value) {
        return value == null ? null : value.trim();
    }

}
