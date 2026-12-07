package com.gunes.DunyaUlkeleri.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gunes.DunyaUlkeleri.service.impl.MultiplayerHistoryService;
import com.gunes.DunyaUlkeleri.service.impl.SocialAccessService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.multiplayer.persistence.enabled", havingValue = "true", matchIfMissing = true)
public class MultiplayerHistoryController {
    private final MultiplayerHistoryService history;
    private final SocialAccessService socialAccess;

    @GetMapping("/api/user/multiplayer-history")
    public List<MultiplayerHistoryService.MatchSummary> list(Authentication authentication) {
        socialAccess.requireAllowed(authentication.getName());
        return history.list(authentication.getName());
    }
}
