package com.gunes.DunyaUlkeleri.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class ExplorerWebE2ETest extends WebBrowserTestSupport {
    private void route(String path, String page) {
        driver.executeScript("location.hash=arguments[0]", path);
        wait.until(visibilityOfElementLocated(By.id(page)));
    }
    private void noHorizontalOverflow() {
        assertEquals(true, driver.executeScript("return document.documentElement.scrollWidth <= innerWidth"));
    }

    @Test
    void mapShows195CountriesAndCountryDetailsAt360Pixels() {
        viewport(360, 800);
        login(username, PASSWORD);
        click("nav-map");
        wait.until(numberOfElementsToBe(testId("map-country"), 195));
        wait.until(visibilityOfElementLocated(By.cssSelector("#map-canvas canvas")));
        noHorizontalOverflow();
        driver.findElement(By.id("map-search")).sendKeys("Türkiye");
        wait.until(numberOfElementsToBe(testId("map-country"), 1));
        click("map-country");
        wait.until(d -> d.findElement(By.id("country-page")).getText().contains("Ankara"));
        assertEquals(true, driver.executeScript("return document.querySelector('.detail-flag').complete && document.querySelector('.detail-flag').naturalWidth > 0"));
        noHorizontalOverflow();
        click("nav-profile");
        wait.until(visibilityOfElementLocated(testId("profile")));
        noHorizontalOverflow();
    }

    @Test
    void practiceAndBotConquestKeepTheirOwnScoreAndStopTimers() {
        login(username, PASSWORD);
        for (String mode : new String[]{"practice", "bot"}) {
            route("/conquest/" + mode, "local-conquest-page");
            new Select(driver.findElement(testId("local-continent"))).selectByValue("Oceania");
            click("local-start");
            String target = wait.until(visibilityOfElementLocated(testId("local-target"))).getText().replace("Hedef: ", "");
            driver.findElement(By.cssSelector(".map-selection summary")).click();
            assertEquals(14, driver.findElements(testId("local-country")).size());
            driver.findElements(testId("local-country")).stream().filter(e -> e.getText().equals(target)).findFirst().orElseThrow().click();
            wait.until(textToBePresentInElementLocated(testId("local-score"), "Sen: 1"));
            driver.findElement(By.id("local-stop")).click();
            assertTrue(driver.findElement(testId("local-feedback")).getText().contains("tamamlandı"));
            assertTrue(driver.findElements(testId("local-country")).stream().noneMatch(WebElement::isEnabled));
        }
    }

    @Test
    void settingsRequireNameConsentAndPersistPreferencesAndAvatar() {
        login(username, PASSWORD);
        route("/settings", "settings-page");
        if (driver.findElement(testId("name-visibility")).isSelected()) click("name-visibility");
        wait.until(d -> !d.findElement(testId("name-visibility")).isSelected());
        click("name-visibility"); wait.until(alertIsPresent()).dismiss();
        assertFalse(driver.findElement(testId("name-visibility")).isSelected());
        click("name-visibility"); wait.until(alertIsPresent()).accept();
        wait.until(d -> d.findElement(testId("name-visibility")).isSelected());
        driver.findElement(By.id("sound-setting")).click();
        boolean sound = driver.findElement(By.id("sound-setting")).isSelected();
        driver.navigate().refresh();
        wait.until(visibilityOfElementLocated(By.id("sound-setting")));
        assertEquals(sound, driver.findElement(By.id("sound-setting")).isSelected());
        assertTrue(driver.findElement(testId("name-visibility")).isSelected());
        click("nav-profile");
        wait.until(visibilityOfElementLocated(By.cssSelector("[data-avatar='3']"))).click();
        wait.until(d -> users.findByUsername(username).orElseThrow().getAvatarId() == 3);
        wait.until(d -> d.findElement(By.id("profile-avatar")).getAttribute("src").endsWith("avatar_3.png"));
    }

    @Test
    void dailyAndEndlessStartThroughTheirOwnControls() {
        login(username, PASSWORD);
        click("nav-game"); click("daily-start");
        wait.until(numberOfElementsToBe(testId("answer"), 4));
        assertTrue(driver.findElement(testId("game-stats")).getText().contains("Can:"));
        click("nav-game"); click("endless-start");
        wait.until(numberOfElementsToBe(testId("answer"), 4));
        assertTrue(driver.findElement(testId("game-stats")).getText().contains("Can: 1"));
        route("/history", "history-page");
        assertFalse(driver.findElement(By.id("history-page")).getText().contains("sunucu hatası"));
    }

    @Test
    void customPhotoUploadsDisplaysAndCanBeRemoved() throws Exception {
        login(username, PASSWORD);
        click("nav-profile");
        var input = wait.until(presenceOfElementLocated(testId("avatar-file")));
        var photo = java.nio.file.Files.createTempFile("web-avatar-", ".png");
        String preset = "avatar_" + users.findByUsername(username).orElseThrow().getAvatarId() + ".png";
        try {
            javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(64, 64,
                    java.awt.image.BufferedImage.TYPE_INT_RGB), "png", photo.toFile());
            input.sendKeys(photo.toAbsolutePath().toString());
            wait.until(d -> d.findElement(By.id("profile-avatar")).getAttribute("src").startsWith("blob:"));
            assertEquals(true, driver.executeScript("return document.querySelector('#profile-avatar').complete && document.querySelector('#profile-avatar').naturalWidth > 0"));
            click("remove-avatar");
            wait.until(d -> d.findElement(By.id("profile-avatar")).getAttribute("src").endsWith(preset));
            driver.navigate().refresh();
            wait.until(d -> d.findElement(By.id("profile-avatar")).getAttribute("src").endsWith(preset));
        } finally { java.nio.file.Files.deleteIfExists(photo); }
    }
}
