package com.gunes.DunyaUlkeleri.e2e;

import com.gunes.DunyaUlkeleri.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.Select;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class StudyWebE2ETest extends WebBrowserTestSupport {
    @Autowired QuestionRepository questions;

    @Test
    void removingAMistakePersistsAndKeepsAnotherUsersRecord() {
        var question = questions.findAll().getFirst();
        String otherName = "other-" + java.util.UUID.randomUUID();
        createUser(otherName);
        for (String name : new String[]{username, otherName}) {
            var user = users.findByUsername(name).orElseThrow();
            user.setFailedQuestions(new HashSet<>(Set.of(question)));
            users.saveAndFlush(user);
        }
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-mistakes");
        wait.until(numberOfElementsToBe(testId("mistake"), 1));
        click("delete-mistake");
        wait.until(visibilityOfElementLocated(testId("mistakes-empty")));
        assertTrue(users.findByUsername(username).orElseThrow().getFailedQuestions().isEmpty());
        assertEquals(1, users.findByUsername(otherName).orElseThrow().getFailedQuestions().size());
        click("nav-dictionary");
        click("nav-mistakes");
        wait.until(visibilityOfElementLocated(testId("mistakes-empty")));
    }

    @Test
    void dictionaryCanRetryNetworkFailureAndShowEmptySearch() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-profile");
        wait.until(visibilityOfElementLocated(testId("profile")));
        driver.executeScript("""
            const original = window.fetch;
            let fail = true;
            window.fetch = (...args) => {
                if (fail && String(args[0]).includes('/api/game/dictionary')) {
                    fail = false;
                    return Promise.reject(new TypeError('simulated offline'));
                }
                return original(...args);
            };
            """);
        click("nav-dictionary");
        wait.until(visibilityOfElementLocated(By.id("retry"))).click();
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        driver.findElement(testId("search")).sendKeys("nonexistent-country-123");
        wait.until(numberOfElementsToBe(testId("country"), 0));
        assertTrue(driver.findElement(testId("country-count")).getText().contains("bulunamadı"));
    }

    @Test
    void leaderboardLoadsTheSelectedCategoryAndItsEmptyState() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        driver.executeScript("""
            const original = window.fetch;
            window.fetch = (...args) => {
                if (String(args[0]).includes('/api/user/leaderboard/')) window.rankingUrl = String(args[0]);
                return original(...args);
            };
            """);
        click("nav-leaderboard");
        wait.until(visibilityOfElementLocated(testId("ranking-empty")));
        new Select(driver.findElement(testId("ranking-category"))).selectByVisibleText("Asya");
        wait.until(d -> String.valueOf(driver.executeScript("return window.rankingUrl")).contains("/Asya?"));
        wait.until(visibilityOfElementLocated(testId("ranking-empty")));
        assertTrue(driver.findElements(testId("ranked-player")).isEmpty());
    }

    @Test
    void webPagesFitANarrowBrowserWithoutHorizontalOverflow() {
        viewport(390, 844);
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        for (String page : new String[]{"dictionary", "game", "profile", "mistakes", "leaderboard"}) {
            click("nav-" + page);
            wait.until(visibilityOfElementLocated(By.id(page + "-page")));
            assertEquals(true, driver.executeScript(
                    "return document.documentElement.scrollWidth <= window.innerWidth"), page);
        }
    }
}
