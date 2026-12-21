package com.gunes.DunyaUlkeleri.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class MultiplayerWebE2ETest extends WebBrowserTestSupport {
    private WebDriverWait waiting(WebDriver browser) { return new WebDriverWait(browser, Duration.ofSeconds(20)); }
    private void press(WebDriver browser, String id) {
        waiting(browser).until(elementToBeClickable(testId(id))).click();
    }
    private void route(ChromeDriver browser, String path, String page) {
        browser.executeScript("location.hash=arguments[0]", path);
        waiting(browser).until(visibilityOfElementLocated(By.id(page)));
    }
    private ChromeDriver peer() {
        String name = "peer-" + UUID.randomUUID();
        createUser(name);
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900", "--disable-dev-shm-usage");
        String binary = System.getenv("CHROME_BINARY");
        if (binary != null && !binary.isBlank()) options.setBinary(binary);
        ChromeDriver peer = new ChromeDriver(options);
        try {
            peer.get("http://127.0.0.1:" + port + "/web/");
            waiting(peer).until(visibilityOfElementLocated(testId("username"))).sendKeys(name);
            peer.findElement(testId("password")).sendKeys(PASSWORD);
            press(peer, "login");
            waiting(peer).until(visibilityOfElementLocated(testId("dashboard-page")));
            return peer;
        } catch (RuntimeException e) { peer.quit(); throw e; }
    }
    private void connected(ChromeDriver browser) {
        waiting(browser).until(textToBePresentInElementLocated(testId("room-connection"), "Canlı"));
    }

    @Test
    void twoBrowsersJoinDuelExchangeAnswersAndRestoreAfterRefresh() {
        login(username, PASSWORD);
        route(driver, "/duel", "duel-entry-page");
        press(driver, "create-room");
        String code = wait.until(visibilityOfElementLocated(testId("duel-code"))).getText();
        connected(driver);
        ChromeDriver peer = peer();
        try {
            route(peer, "/duel", "duel-entry-page");
            peer.findElement(testId("room-code")).sendKeys(code);
            press(peer, "join-room");
            connected(peer);
            String question = waiting(peer).until(visibilityOfElementLocated(testId("duel-question"))).getText();
            wait.until(textToBePresentInElementLocated(testId("duel-question"), question));
            assertEquals(4, driver.findElements(testId("duel-answer")).size());
            press(driver, "duel-answer");
            wait.until(d -> d.findElements(By.cssSelector("[data-testid='duel-answer']:disabled")).size() == 4);
            waiting(peer).until(d -> {
                try {
                    return !d.findElement(By.id("duel-feedback")).getText().isBlank();
                } catch (StaleElementReferenceException ignored) {
                    return false;
                }
            });
            driver.navigate().refresh();
            connected(driver);
            wait.until(visibilityOfElementLocated(testId("duel-question")));
            assertEquals(code, driver.findElement(testId("duel-code")).getText());
            driver.findElement(By.id("duel-leave")).click();
            wait.until(visibilityOfElementLocated(By.id("duel-entry-page")));
            waiting(peer).until(visibilityOfElementLocated(testId("duel-result")));
        } finally { peer.quit(); }
    }

    @Test
    void conquestHostAndParticipantReadyStartScorePauseAndResumeOverWebSocket() {
        login(username, PASSWORD);
        route(driver, "/conquest/online", "conquest-entry-page");
        new Select(driver.findElement(testId("room-region"))).selectByValue("Oceania");
        press(driver, "create-room");
        String code = wait.until(visibilityOfElementLocated(testId("lobby-code"))).getText();
        connected(driver);
        assertEquals("Oda sahibi", driver.findElement(testId("lobby-role")).getText());
        ChromeDriver peer = peer();
        try {
            route(peer, "/conquest/online", "conquest-entry-page");
            peer.findElement(testId("room-code")).sendKeys(code);
            press(peer, "join-room");
            connected(peer);
            assertEquals("Katılımcı", peer.findElement(testId("lobby-role")).getText());
            assertFalse(peer.findElement(testId("start-room")).isDisplayed());
            press(driver, "ready"); press(peer, "ready");
            press(driver, "start-room");
            connected(driver); connected(peer);
            String target = wait.until(visibilityOfElementLocated(testId("conquest-target"))).getText();
            waiting(peer).until(textToBePresentInElementLocated(testId("conquest-target"), target));
            WebElement canvas = wait.until(visibilityOfElementLocated(By.cssSelector("#conquest-map canvas")));
            assertFalse(peer.findElement(testId("conquest-pause")).isDisplayed());
            driver.findElement(By.cssSelector(".map-selection summary")).click();
            String country = target.replace("Hedef: ", "");
            driver.findElements(testId("conquest-country")).stream().filter(e -> e.getText().equals(country)).findFirst().orElseThrow().click();
            wait.until(textToBePresentInElementLocated(By.id("conquest-players"), "1 puan"));
            waiting(peer).until(textToBePresentInElementLocated(By.id("conquest-players"), "1 puan"));
            assertEquals(canvas, driver.findElement(By.cssSelector("#conquest-map canvas")), "WS updates must preserve map instance");
            press(driver, "conquest-pause");
            wait.until(visibilityOfElementLocated(testId("resume-room")));
            waiting(peer).until(visibilityOfElementLocated(testId("lobby-role")));
            assertFalse(peer.findElement(testId("resume-room")).isDisplayed());
            press(driver, "resume-room");
            wait.until(visibilityOfElementLocated(testId("conquest-target")));
            waiting(peer).until(visibilityOfElementLocated(testId("conquest-target")));
            driver.findElement(By.id("conquest-leave")).click();
            wait.until(visibilityOfElementLocated(By.id("conquest-entry-page")));
        } finally { peer.quit(); }
    }

    @Test
    void botDuelStartsWithoutASecondHuman() {
        login(username, PASSWORD);
        route(driver, "/duel", "duel-entry-page");
        press(driver, "duel-bot"); connected(driver);
        wait.until(visibilityOfElementLocated(testId("duel-question")));
        assertEquals(2, driver.findElements(By.cssSelector("#duel-players li")).size());
        assertEquals(4, driver.findElements(testId("duel-answer")).size());
    }
}
