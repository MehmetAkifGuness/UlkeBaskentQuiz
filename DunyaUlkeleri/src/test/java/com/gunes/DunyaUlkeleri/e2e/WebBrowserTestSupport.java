// YDG web E2E fixtures. Mail is captured by a test double.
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
        "spring.flyway.enabled=true", "spring.flyway.target=4",
        "spring.jpa.hibernate.ddl-auto=update", "app.multiplayer.persistence.enabled=true",
        "jwt.secret=selenium-test-only-secret-32-characters-minimum"
})
@ActiveProfiles("test")
abstract class WebBrowserTestSupport {
    @Autowired com.gunes.DunyaUlkeleri.security.RateLimitingFilter rateLimiter;
    @org.springframework.boot.test.mock.mockito.MockBean org.springframework.mail.javamail.JavaMailSender mail;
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
    protected final java.util.List<String> fixtureNames = new java.util.ArrayList<>();
    protected ChromeDriver driver;
    protected WebDriverWait wait;
    protected String username;
    protected static final String PASSWORD = "OnlyForLocalE2E-2026!";

    @BeforeEach
    void prepare() {
        ((java.util.Map<?, ?>) org.springframework.test.util.ReflectionTestUtils
                .getField(rateLimiter, "buckets")).clear();
        org.mockito.Mockito.when(mail.createMimeMessage()).thenAnswer(call ->
                new jakarta.mail.internet.MimeMessage((jakarta.mail.Session) null));
        username = "e2e-"  + UUID.randomUUID();
        createUser(username);
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900", "--disable-dev-shm-usage");
        String binary = System.getenv("CHROME_BINARY");
        if (binary != null && !binary.isBlank()) options.setBinary(binary);
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        // Poll conditions locate elements again when async page updates replace their DOM nodes.
        wait.ignoring(StaleElementReferenceException.class);
        driver.get("http://127.0.0.1:" + port + "/web/");
    }

    protected void createUser(String name) {
        User user = new User();
        user.setUsername(name);
        user.setEmail("web-" + UUID.randomUUID() + "@example.test");
        user.setPassword(encoder.encode(PASSWORD));
        user.setVerified(true);
        users.saveAndFlush(user);
        fixtureNames.add(name);
    }

    protected By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }
    protected void click(String id) {
        if (id.startsWith("nav-") && ((Number) driver.executeScript("return innerWidth")).intValue() <= 760
                && java.util.Set.of("nav-dictionary", "nav-mistakes", "nav-history", "nav-settings").contains(id)
                && driver.findElements(testId(id)).stream().noneMatch(WebElement::isDisplayed)) {
            driver.findElement(By.cssSelector(".mobile-tools summary")).click();
        }
        var target = wait.until(d -> d.findElements(testId(id)).stream()
                .filter(WebElement::isDisplayed).filter(WebElement::isEnabled).findFirst().orElse(null));
        driver.executeScript("arguments[0].scrollIntoView({block:'center'})", target);
        target.click();
    }
    protected void viewport(int width, int height) {
        driver.executeCdpCommand("Emulation.setDeviceMetricsOverride", java.util.Map.of(
                "width", width, "height", height, "deviceScaleFactor", 1, "mobile", true));
        assertEquals((long) width, driver.executeScript("return innerWidth"));
    }
    protected void login(String name, String password) {
        wait.until(visibilityOfElementLocated(testId("username"))).clear();
        driver.findElement(testId("username")).sendKeys(name);
        driver.findElement(testId("password")).clear();
        driver.findElement(testId("password")).sendKeys(password);
        click("login");
        wait.until(d -> !d.findElements(testId("dashboard-page")).isEmpty()
                || "true".equals(d.findElement(testId("notice")).getAttribute("data-error")));
        if (!driver.findElements(testId("dashboard-page")).isEmpty()) {
            click("nav-dictionary");
            wait.until(textToBePresentInElementLocated(testId("country-count"), "195"));
        }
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
                for (String name : fixtureNames) {
                    if (users.existsByUsername(name)) userService.deleteAccount(name);
                }
                for (String name : fixtureNames) assertFalse(users.existsByUsername(name));
                fixtureNames.clear();
            }
        }
    }
}
