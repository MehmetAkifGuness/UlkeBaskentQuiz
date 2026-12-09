package com.gunes.DunyaUlkeleri.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerGuestEndpointTest {
    @Autowired MockMvc mvc;

    @Test
    void guestAccountCannotBeCreated() throws Exception {
        mvc.perform(post("/api/auth/guest"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GUEST_LOGIN_REMOVED"));
    }
}
