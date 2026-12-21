package com.gunes.DunyaUlkeleri.e2e;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class AccountWebE2ETest extends WebBrowserTestSupport {
    private void enter(String id, String value) {
        var input = wait.until(visibilityOfElementLocated(testId(id)));
        input.clear();
        input.sendKeys(value);
    }

    private String registerNewAccount() {
        String name = "web-" + UUID.randomUUID().toString().substring(0, 8);
        fixtureNames.add(name);
        click("show-register");
        enter("register-username", name);
        enter("register-email", name + "@example.test");
        enter("register-password", PASSWORD);
        click("register");
        wait.until(visibilityOfElementLocated(testId("verify-code")));
        return name;
    }

    @Test
    void browserRegistrationVerificationAndPasswordResetUseRealApis() {
        String name = registerNewAccount();
        var account = users.findByUsername(name).orElseThrow();
        assertFalse(account.isVerified());
        enter("verify-code", account.getVerificationCode());
        click("verify");
        wait.until(visibilityOfElementLocated(testId("login")));
        assertTrue(users.findByUsername(name).orElseThrow().isVerified());
        login(name, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("logout");
        wait.until(visibilityOfElementLocated(testId("login")));
        click("show-forgot");
        enter("forgot-email", name + "@example.test");
        click("forgot");
        wait.until(visibilityOfElementLocated(testId("reset-code")));
        enter("reset-code", users.findByUsername(name).orElseThrow().getResetCode());
        enter("reset-password", "NewBrowserPassword-2026!");
        click("reset");
        wait.until(visibilityOfElementLocated(testId("login")));
        login(name, PASSWORD);
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        login(name, "NewBrowserPassword-2026!");
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
    }

    @Test
    void wrongVerificationCodeKeepsProtectedPagesHidden() {
        String name = registerNewAccount();
        String actual = users.findByUsername(name).orElseThrow().getVerificationCode();
        enter("verify-code", actual.equals("000000") ? "111111" : "000000");
        click("verify");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertFalse(users.findByUsername(name).orElseThrow().isVerified());
        assertTrue(driver.findElements(testId("nav-profile")).stream().noneMatch(org.openqa.selenium.WebElement::isDisplayed));
    }

    @Test
    void duplicateRegistrationDisplaysTheServerConflict() {
        click("show-register");
        enter("register-username", username);
        enter("register-email", "new-" + UUID.randomUUID() + "@example.test");
        enter("register-password", PASSWORD);
        click("register");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertTrue(driver.findElement(testId("register")).isDisplayed());
        assertTrue(driver.findElements(testId("verify-code")).stream().noneMatch(org.openqa.selenium.WebElement::isDisplayed));
        assertEquals("", driver.findElement(testId("register-password")).getAttribute("value"));
    }

    @Test
    void renamePreservesTheNewSessionAndSurvivesAnotherLogin() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-profile");
        wait.until(textToBePresentInElementLocated(testId("profile"), username));
        String renamed = "renamed-" + UUID.randomUUID().toString().substring(0, 8);
        fixtureNames.add(renamed);
        enter("new-username", renamed);
        click("rename");
        wait.until(textToBePresentInElementLocated(testId("profile"), renamed));
        assertFalse(users.existsByUsername(username));
        click("nav-dictionary");
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("logout");
        wait.until(visibilityOfElementLocated(testId("login")));
        login(renamed, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-profile");
        wait.until(textToBePresentInElementLocated(testId("profile"), renamed));
    }

    @Test
    void accountDeletionRequiresExactConfirmationAndRevokesLogin() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        click("nav-profile");
        wait.until(textToBePresentInElementLocated(testId("profile"), username));
        driver.findElement(By.cssSelector(".danger-zone summary")).click();
        assertFalse(driver.findElement(testId("delete-account")).isEnabled());
        enter("delete-confirmation", "SIL");
        assertFalse(driver.findElement(testId("delete-account")).isEnabled());
        enter("delete-confirmation", "SİL");
        click("delete-account");
        wait.until(visibilityOfElementLocated(testId("login")));
        assertFalse(users.existsByUsername(username));
        login(username, PASSWORD);
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertTrue(driver.findElements(testId("nav-profile")).stream().noneMatch(org.openqa.selenium.WebElement::isDisplayed));
    }
}
