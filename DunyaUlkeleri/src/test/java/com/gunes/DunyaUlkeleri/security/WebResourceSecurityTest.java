package com.gunes.DunyaUlkeleri.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebResourceSecurityTest {
    @Autowired MockMvc mvc;

    @Test
    void webEntryRedirectsToThePublicClient() throws Exception {
        mvc.perform(get("/web/")).andExpect(status().isFound())
                .andExpect(redirectedUrl("/web/index.html"));
    }

    @Test
    void webResourcesAreAvailableBeforeLogin() throws Exception {
        for (String resource : new String[]{"index.html", "app.css", "api.js", "app.js"}) {
            mvc.perform(get("/web/" + resource)).andExpect(status().isOk());
        }
    }

    @Test
    void publicClientDoesNotOpenProtectedApis() throws Exception {
        for (String path : new String[]{"/api/user/profile", "/api/game/dictionary",
                "/api/user/session", "/api/user/multiplayer-history"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
    }
}
