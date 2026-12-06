package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class GuestAccountCleanupService {
    private static final int RETENTION_DAYS = 45;
    private static final int BATCH_SIZE = 50;

    private final UserRepository userRepository;
    private final UserService userService;

    @Scheduled(cron = "0 15 4 * * *", zone = "UTC")
    public void deleteExpiredGuests() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(RETENTION_DAYS);
        long lastId = 0;
        while (true) {
            List<User> guests = userRepository
                    .findByIsGuestTrueAndCreationDateBeforeAndIdGreaterThanOrderByIdAsc(
                            cutoff, lastId, PageRequest.of(0, BATCH_SIZE));
            if (guests.isEmpty()) return;

            for (User guest : guests) {
                lastId = guest.getId();
                try {
                    userService.deleteAccount(guest.getUsername());
                } catch (RuntimeException error) {
                    log.warn("Expired guest account {} could not be deleted", guest.getId(), error);
                }
            }
            if (guests.size() < BATCH_SIZE) return;
        }
    }
}
