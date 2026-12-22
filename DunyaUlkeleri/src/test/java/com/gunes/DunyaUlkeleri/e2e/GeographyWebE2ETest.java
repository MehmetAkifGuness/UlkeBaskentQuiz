package com.gunes.DunyaUlkeleri.e2e;

import com.gunes.DunyaUlkeleri.entity.User;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class GeographyWebE2ETest extends WebBrowserTestSupport {
    private void loseNextCommittedResponse(String path) {
        driver.executeScript("""
            const originalFetch = window.fetch;
            window.lostResponse = false;
            window.fetch = (...args) => {
                const response = originalFetch(...args);
                if (!window.lostResponse && String(args[0]).includes(arguments[0])) {
                    window.lostResponse = true;
                    return response.then(async result => {
                        await result.text();
                        throw new TypeError('Simulated response loss after server commit');
                    });
                }
                return response;
            };
            """, path);
    }

    @Test
    void lostAnswerResponseRequiresReadOnlyRecoveryNotReplay() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-game"); click("start");
        wait.until(elementToBeClickable(testId("answer")));
        loseNextCommittedResponse("/api/game/submit");
        click("answer");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertTrue(driver.findElements(testId("answer")).isEmpty());
        assertFalse(driver.findElement(By.id("retry")).isDisplayed());
        click("resume");
        wait.until(numberOfElementsToBe(testId("answer"), 4));
    }

    @Test
    void lostStartResponseRequiresReadOnlyRecoveryNotRetry() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-game");
        loseNextCommittedResponse("/api/game/start");
        click("start");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertFalse(driver.findElement(By.id("retry")).isDisplayed());
        click("resume");
        wait.until(numberOfElementsToBe(testId("answer"), 4));
    }

    @Test
    void flagGameCanResumeWithItsFlagInTheBrowser() {
        login(username, PASSWORD);
        click("nav-game");
        new org.openqa.selenium.support.ui.Select(wait.until(visibilityOfElementLocated(testId("mode")))).selectByValue("FLAG_TO_COUNTRY");
        click("start");
        wait.until(visibilityOfElementLocated(testId("question-flag")));
        click("nav-game");
        click("resume");
        wait.until(visibilityOfElementLocated(testId("question-flag")));
        wait.until(numberOfElementsToBe(testId("answer"), 4));
    }

    @Test
    void realUserCanExplorePlaySeeProfileAndLogout() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        driver.findElement(testId("search")).sendKeys("Almanya");
        wait.until(numberOfElementsToBe(testId("country"), 1));
        click("country");
        assertTrue(driver.findElement(testId("country-detail")).getText().contains("Berlin"));
        click("nav-game");
        click("start");
        wait.until(visibilityOfElementLocated(testId("question")));
        wait.until(numberOfElementsToBe(testId("answer"), 4));
        assertEquals(4, driver.findElements(testId("answer")).size());
        click("answer");
        wait.until(d -> !d.findElement(testId("answer-feedback")).getText().isBlank());
        assertTrue(driver.findElement(testId("game-stats")).getText().contains("Skor:"));
        click("nav-profile");
        wait.until(textToBePresentInElementLocated(testId("profile"), username));
        click("logout");
        wait.until(visibilityOfElementLocated(testId("login")));
        driver.navigate().refresh();
        assertTrue(wait.until(visibilityOfElementLocated(testId("login"))).isDisplayed());
    }

    @Test
    void rapidDoubleAnswerSubmitsOnlyOnce() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-game");
        click("start");
        wait.until(elementToBeClickable(testId("answer")));
        driver.executeScript("""
            window.answerRequestCount = 0;
            const originalFetch = window.fetch;
            window.fetch = (...args) => {
                if (String(args[0]).includes('/api/game/submit')) window.answerRequestCount++;
                return originalFetch(...args);
            };
            const answer = document.querySelector('[data-testid=answer]');
            answer.click(); answer.click();
            """);
        wait.until(d -> !d.findElement(testId("answer-feedback")).getText().isBlank());
        assertEquals(1L, driver.executeScript("return window.answerRequestCount"));
    }

    @Test
    void lateQuizResponseCannotRestoreThePreviousAccountAfterLogout() {
        login(username, PASSWORD);
        click("nav-game");
        driver.executeScript("""
            const originalFetch = window.fetch;
            window.fetch = (...args) => {
                const response = originalFetch(...args);
                if (!String(args[0]).includes('/api/game/start')) return response;
                return response.then(async result => {
                    const body = await result.text();
                    return new Promise(resolve => {
                        window.releaseQuizResponse = () => resolve(new Response(body, {
                            status: result.status, headers: result.headers
                        }));
                    });
                });
            };
            """);
        click("start");
        wait.until(d -> Boolean.TRUE.equals(driver.executeScript("return typeof window.releaseQuizResponse === 'function'")));
        click("logout");
        wait.until(visibilityOfElementLocated(testId("login")));
        driver.executeAsyncScript("const done = arguments[0]; window.releaseQuizResponse(); setTimeout(done, 0);");
        String other = "next-" + UUID.randomUUID();
        createUser(other);
        login(other, PASSWORD);
        click("nav-game");
        wait.until(elementToBeClickable(testId("start")));
        assertTrue(driver.findElements(testId("question")).isEmpty());
        assertTrue(driver.findElements(testId("answer")).isEmpty());
    }

    @Test
    void invalidPasswordKeepsProtectedViewsHidden() {
        login(username, "definitely-wrong");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertTrue(driver.findElement(testId("login")).isDisplayed());
        assertTrue(driver.findElements(testId("nav-profile")).stream().noneMatch(WebElement::isDisplayed));
    }

    @Test
    void serverRevocationReturnsTheClientToLogin() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        User user = users.findByUsername(username).orElseThrow();
        user.setActiveTokenId(null);
        users.saveAndFlush(user);
        driver.executeScript("""
            const originalFetch = window.fetch;
            window.fetch = (...args) => originalFetch(...args).then(response =>
                response.status === 401 ? new Response('<html>expired</html>', {status:401}) : response);
            """);
        click("nav-profile");
        assertTrue(wait.until(visibilityOfElementLocated(testId("login"))).isDisplayed());
        assertTrue(driver.findElements(testId("nav-profile")).stream().noneMatch(WebElement::isDisplayed));
    }

    @Test
    void profileTreatsHtmlInANameAsText() {
        String name = "<img src=x onerror=alert(1)>" + UUID.randomUUID();
        createUser(name);
        login(name, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-profile");
        wait.until(textToBePresentInElementLocated(testId("profile"), name));
        assertTrue(driver.findElements(By.cssSelector("#profile img")).isEmpty());
        assertThrows(NoAlertPresentException.class, () -> driver.switchTo().alert());
    }

}
