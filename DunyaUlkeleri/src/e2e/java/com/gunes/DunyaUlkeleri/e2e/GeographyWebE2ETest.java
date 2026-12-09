package com.gunes.DunyaUlkeleri.e2e;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.UserService;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.flyway.enabled=true", "spring.flyway.target=3",
        "spring.jpa.hibernate.ddl-auto=update", "app.multiplayer.persistence.enabled=true",
        "jwt.secret=selenium-test-only-secret-32-characters-minimum"
})
@ActiveProfiles("test")
class GeographyWebE2ETest {
    @DynamicPropertySource
    static void testDatabase(DynamicPropertyRegistry registry) {
        String url = System.getenv("CODEX_TEST_DB_URL");
        if (url == null || !url.matches("jdbc:postgresql://(localhost|127\\.0\\.0\\.1):[0-9]+/codex_[A-Za-z0-9_]+")) {
            throw new IllegalStateException("E2E requires an explicit localhost codex_* PostgreSQL test database");
        }
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.datasource.username", () -> System.getenv("CODEX_TEST_DB_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("CODEX_TEST_DB_PASSWORD"));
    }

    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired UserService userService;
    private final java.util.List<String> fixtureNames = new java.util.ArrayList<>();
    private ChromeDriver driver;
    private WebDriverWait wait;
    private String username;
    private static final String PASSWORD = "OnlyForLocalE2E-2026!";

    @BeforeEach
    void prepare() {
        username = "e2e-" + UUID.randomUUID();
        createUser(username);
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900", "--disable-dev-shm-usage");
        String binary = System.getenv("CHROME_BINARY");
        if (binary != null && !binary.isBlank()) options.setBinary(binary);
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get("http://127.0.0.1:" + port + "/web/");
    }

    private void createUser(String name) {
        User user = new User();
        user.setUsername(name);
        user.setPassword(encoder.encode(PASSWORD));
        user.setVerified(true);
        users.saveAndFlush(user);
        fixtureNames.add(name);
    }

    private By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }
    private void click(String id) { wait.until(elementToBeClickable(testId(id))).click(); }
    private void login(String name, String password) {
        driver.findElement(testId("username")).sendKeys(name);
        driver.findElement(testId("password")).sendKeys(password);
        click("login");
    }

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
    void flagGameResumeExplainsTheMobileOnlyQuestion() {
        login(username, PASSWORD);
        wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        assertEquals(true, driver.executeAsyncScript("""
            const done = arguments[arguments.length - 1];
            import('/web/api.js').then(m => m.apiRequest(
                '/game/start?category=Avrupa&mode=FLAG_TO_COUNTRY', {method:'POST'}))
                .then(() => done(true)).catch(() => done(false));
            """));
        click("nav-game"); click("resume");
        wait.until(visibilityOfElementLocated(testId("question")));
        assertTrue(driver.findElement(testId("question")).getText().contains("mobil"));
        assertTrue(driver.findElements(testId("answer")).isEmpty());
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
    void invalidPasswordKeepsProtectedViewsHidden() {
        login(username, "definitely-wrong");
        wait.until(d -> "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        assertTrue(driver.findElement(testId("login")).isDisplayed());
        assertFalse(driver.findElement(testId("nav-profile")).isDisplayed());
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
        assertFalse(driver.findElement(testId("nav-profile")).isDisplayed());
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

    @AfterEach
    void closeBrowser(TestInfo info) throws Exception {
        try {
            if (driver == null) return;
            Path dir = Path.of("target", "e2e-artifacts");
            Files.createDirectories(dir);
            String name = info.getTestMethod().orElseThrow().getName();
            Files.write(dir.resolve(name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(dir.resolve(name + "-browser.log"),
                    driver.manage().logs().get("browser").getAll().toString());
        } finally {
            try {
                if (driver != null) driver.quit();
            } finally {
                for (String name : fixtureNames) userService.deleteAccount(name);
                for (String name : fixtureNames) assertFalse(users.existsByUsername(name));
                fixtureNames.clear();
            }
        }
    }
}
