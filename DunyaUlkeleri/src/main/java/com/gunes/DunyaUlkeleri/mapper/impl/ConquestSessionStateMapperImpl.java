package com.gunes.DunyaUlkeleri.mapper.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.gunes.DunyaUlkeleri.dto.response.ConquestPlayerDto;
import com.gunes.DunyaUlkeleri.dto.response.ConquestRoundDto;
import com.gunes.DunyaUlkeleri.dto.response.ConquestSessionStateDto;
import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayerType;
import com.gunes.DunyaUlkeleri.mapper.ConquestSessionStateMapper;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.impl.PublicPlayerIdentity;

@Service
@RequiredArgsConstructor
public class ConquestSessionStateMapperImpl
        implements ConquestSessionStateMapper {

    private final UserRepository userRepository;

    @Override
    public ConquestSessionStateDto toStateDto(
            ConquestGameSession session,
            String lastEventMessage,
            String lastWinnerPlayerId,
            boolean roundLocked
    ) {
        final List<ConquestPlayer> sessionPlayers = Optional.ofNullable(session.getPlayers())
                .orElseGet(List::of)
                .stream()
                .filter(Objects::nonNull)
                .toList();
        final List<ConquestPlayerDto> players = IntStream.range(0, sessionPlayers.size())
                .mapToObj(index -> {
                    ConquestPlayer p = sessionPlayers.get(index);
                    String displayName = p.getType() == ConquestPlayerType.BOT
                            ? "Bot"
                            : PublicPlayerIdentity.name(
                                    userRepository.findByUsername(p.getUsername()).orElse(null), index + 1);
                    return new ConquestPlayerDto(
                        p.getPlayerId(),
                        displayName,
                        p.getColorHex(),
                        p.getType() == null ? null : p.getType().name(),
                        p.getScore(),
                        p.getConqueredCount(),
                        p.getRemainingLives(),
                        p.isConnected(),
                        p.isReady()
                    );
                })
                .toList();

        final ConquestRoundDto roundDto = session.getCurrentRound() == null
                ? null
                : new ConquestRoundDto(
                        session.getCurrentRound().getRoundNumber(),
                        session.getCurrentRound().getTargetIsoCode(),
                        session.getCurrentRound().getTargetCountryName(),
                        session.getCurrentRound().isLocked(),
                        session.getCurrentRound().getWinnerPlayerId(),
                        session.getCurrentRound().getStartedAt(),
                        session.getCurrentRound().getFinishedAt()
                );

        return new ConquestSessionStateDto(
                session.getSessionId(),
                session.getRoomCode(),
                session.getStatus() == null ? null : session.getStatus().name(),
                session.getSelectedContinentFilter(),
                session.getHostPlayerId(),
                session.isQuickMatch(),
                session.isPauseUsed(),
                players,
                session.getConqueredCountryColors(),
                roundDto,
                session.getPlayableIsoCodes(),
                lastEventMessage,
                lastWinnerPlayerId,
                roundLocked
        );
    }
}
