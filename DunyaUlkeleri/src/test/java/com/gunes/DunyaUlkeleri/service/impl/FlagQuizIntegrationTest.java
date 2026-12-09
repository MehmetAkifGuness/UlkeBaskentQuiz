package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.entity.Question;
import com.gunes.DunyaUlkeleri.repository.QuestionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.GameService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("integration")
@SpringBootTest
@ActiveProfiles("test")
class FlagQuizIntegrationTest {
    @Autowired GameService games;
    @Autowired UserRepository users;
    @Autowired QuestionRepository questions;

    @Test
    void flagQuestionAndResumedQuestionAskForTheCountry() {
        for (int i = 0; i < 4; i++) {
            Question question = new Question();
            question.setCountryName("FlagTestCountry" + i);
            question.setCapitalName("FlagTestCapital" + i);
            question.setContinent("TestFlagRegion");
            questions.save(question);
        }
        User player = new User();
        player.setUsername("flag-" + UUID.randomUUID());
        player.setEmail(UUID.randomUUID() + "@example.test");
        player.setVerified(true);
        users.saveAndFlush(player);

        var started = games.startGame(player.getUsername(), "TestFlagRegion", "FLAG_TO_COUNTRY");
        assertEquals("Bu bayrak hangi ülkeye ait?", started.getQuestionText());
        assertTrue(started.getOptions().contains(started.getCountryName()));

        var resumed = games.resumeGame(player.getUsername());
        assertEquals(started.getCountryName(), resumed.getCountryName());
        assertEquals("Bu bayrak hangi ülkeye ait?", resumed.getQuestionText());
        assertTrue(resumed.getOptions().contains(resumed.getCountryName()));
    }
}
