package com.gunes.DunyaUlkeleri.e2e;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

class LegalDeletionWebE2ETest extends WebBrowserTestSupport {
    private HttpServer page;
    private HttpClient client;
    private final AtomicInteger logins = new AtomicInteger();
    private final AtomicInteger deletions = new AtomicInteger();
    private final AtomicBoolean sentCookie = new AtomicBoolean();

    @BeforeEach
    void openLegalPage() throws IOException {
        client = HttpClient.newHttpClient();
        page = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        page.createContext("/", this::serve);
        page.start();
        driver.get("http://127.0.0.1:" + page.getAddress().getPort() + "/account-deletion");
        wait.until(visibilityOfElementLocated(By.id("delete-form")));
        driver.manage().addCookie(new Cookie("test-sentinel", "must-not-be-sent"));
    }

    @AfterEach
    void stopLegalPage() {
        if (page != null) page.stop(0);
        if (client != null) client.close();
    }

    private void serve(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/api/auth/login") || path.equals("/api/user/account")) {
                if (path.endsWith("login")) logins.incrementAndGet(); else deletions.incrementAndGet();
                if (exchange.getRequestHeaders().containsKey("Cookie")) sentCookie.set(true);
                var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                        .timeout(Duration.ofSeconds(10))
                        .method(exchange.getRequestMethod(), HttpRequest.BodyPublishers.ofByteArray(
                                exchange.getRequestBody().readAllBytes()));
                for (String header : new String[]{"Content-Type", "Authorization"}) {
                    String value = exchange.getRequestHeaders().getFirst(header);
                    if (value != null) request.header(header, value);
                }
                var response = client.send(request.build(), HttpResponse.BodyHandlers.ofByteArray());
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(response.statusCode(), response.statusCode() == 204 ? -1 : response.body().length);
                if (response.statusCode() != 204) exchange.getResponseBody().write(response.body());
                return;
            }
            String file = switch (path) {
                case "/account-deletion" -> "account-deletion.html";
                case "/delete.js" -> "delete.js";
                case "/legal.css" -> "legal.css";
                default -> null;
            };
            if (file == null) { exchange.sendResponseHeaders(404, -1); return; }
            exchange.getResponseHeaders().set("Content-Type", file.endsWith(".js") ? "text/javascript"
                    : file.endsWith(".css") ? "text/css" : "text/html; charset=utf-8");
            byte[] body = Files.readAllBytes(Path.of("..", "deploy", "legal", file));
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException(exception);
        }
    }

    private void submit(String password, String confirmation) {
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("confirmation")).sendKeys(confirmation);
        driver.findElement(By.cssSelector("button[type=submit]")).click();
    }

    @Test
    void successfulDeletionUsesRealApisAndClearsCredentials() {
        submit(PASSWORD, "SİL");
        wait.until(textToBePresentInElementLocated(By.id("status"), "Hesabınız silindi."));
        assertFalse(users.existsByUsername(username));
        assertEquals(1, logins.get());
        assertEquals(1, deletions.get());
        assertFalse(sentCookie.get());
        assertEquals("", driver.findElement(By.id("password")).getAttribute("value"));
        assertEquals(0L, driver.executeScript("return localStorage.length + sessionStorage.length"));
        assertTrue(driver.findElement(By.cssSelector("button[type=submit]")).isEnabled());
    }

    @Test
    void wrongCredentialsNeverDeleteTheAccount() {
        submit("incorrect-password", "SİL");
        wait.until(textToBePresentInElementLocated(By.id("status"), "doğrulanamadı"));
        assertTrue(users.existsByUsername(username));
        assertEquals(1, logins.get());
        assertEquals(0, deletions.get());
        assertEquals("", driver.findElement(By.id("password")).getAttribute("value"));
    }

    @Test
    void missingConfirmationNeverSendsCredentials() {
        submit(PASSWORD, "hayır");
        wait.until(textToBePresentInElementLocated(By.id("status"), "SİL onayı gerekli"));
        assertEquals(0, logins.get());
        assertEquals(0, deletions.get());
        assertTrue(users.existsByUsername(username));
    }
}
