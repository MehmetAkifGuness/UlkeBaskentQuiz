package com.gunes.DunyaUlkeleri.mapper.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import com.gunes.DunyaUlkeleri.dto.response.DuelPlayerDto;
import com.gunes.DunyaUlkeleri.dto.response.DuelRoundDto;
import com.gunes.DunyaUlkeleri.dto.response.DuelSessionStateDto;
import com.gunes.DunyaUlkeleri.entity.DuelGameSession;
import com.gunes.DunyaUlkeleri.entity.DuelGameStatus;
import com.gunes.DunyaUlkeleri.entity.DuelPlayer;
import com.gunes.DunyaUlkeleri.entity.DuelRound;
import com.gunes.DunyaUlkeleri.mapper.DuelSessionStateMapper;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.impl.PublicPlayerIdentity;

@Component
@RequiredArgsConstructor
public class DuelSessionStateMapperImpl implements DuelSessionStateMapper {

    private final UserRepository userRepository;

    @Override
    public DuelSessionStateDto toStateDto(DuelGameSession session, String lastEventMessage) {
        if (session == null) return null;

        List<DuelPlayer> sessionPlayers = Optional.ofNullable(session.getPlayers())
                .orElseGet(List::of)
                .stream()
                .filter(Objects::nonNull)
                .toList();
        List<DuelPlayerDto> players = IntStream.range(0, sessionPlayers.size())
                .mapToObj(index -> {
                    DuelPlayer p = sessionPlayers.get(index);
                    String displayName = session.isVsBot() && p.getPlayerId().equals(session.getBotPlayerId())
                            ? "Bot"
                            : PublicPlayerIdentity.name(
                                    userRepository.findByUsername(p.getUsername()).orElse(null), index + 1);
                    return new DuelPlayerDto(
                        p.getPlayerId(),
                        displayName,
                        p.getScore(),
                        p.isConnected()
                    );
                })
                .toList();

        DuelRoundDto roundDto = toRoundDto(session);

        final boolean finished = session.getStatus() == DuelGameStatus.FINISHED;
        final String winnerUsername = finished ? computeWinnerUsername(sessionPlayers, players) : null;

        return new DuelSessionStateDto(
                session.getSessionId(),
                session.getRoomCode(),
                session.getStatus() == null ? null : session.getStatus().name(),
                session.getCategory(),
                session.getMode(),
                session.isQuickMatch(),
                lastEventMessage,
                session.getLastAnsweredPlayerId(),
                session.getLastAnswerCorrect(),
                session.getLastAnsweredRoundNumber(),
                winnerUsername,
                finished,
                players,
                roundDto
        );
    }

    private DuelRoundDto toRoundDto(DuelGameSession session) {
        final DuelRound round = session.getCurrentRound();
        if (round == null) return null;

        final boolean finished = session.getStatus() == DuelGameStatus.FINISHED;
        final String correctAnswer = (round.isLocked() || finished) ? round.getCorrectAnswer() : null;

        return new DuelRoundDto(
                round.getRoundNumber(),
                round.getQuestionText(),
                round.getOptions(),
                round.isLocked(),
                round.getWinnerPlayerId(),
                round.getStartedAt(),
                round.getDeadlineAt(),
                correctAnswer
        );
    }

    private String computeWinnerUsername(List<DuelPlayer> sessionPlayers, List<DuelPlayerDto> publicPlayers) {
        if (sessionPlayers.size() != 2) return null;

        DuelPlayer p1 = sessionPlayers.get(0);
        DuelPlayer p2 = sessionPlayers.get(1);
        if (p1.getScore() == p2.getScore()) return null;

        DuelPlayer winner = sessionPlayers.stream()
                .max(Comparator.comparingInt(DuelPlayer::getScore))
                .orElse(null);
        if (winner == null) return null;
        return publicPlayers.stream()
                .filter(player -> winner.getPlayerId().equals(player.getPlayerId()))
                .map(DuelPlayerDto::getUsername)
                .findFirst()
                .orElse(null);
    }
}

