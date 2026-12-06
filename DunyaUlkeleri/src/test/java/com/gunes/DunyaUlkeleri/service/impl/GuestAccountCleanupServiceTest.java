package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuestAccountCleanupServiceTest {
    @Test
    void deletesExpiredGuestsInBoundedBatches() {
        UserRepository users = mock(UserRepository.class);
        UserService accounts = mock(UserService.class);
        User guest = new User();
        guest.setId(7);
        guest.setUsername("Misafir_expired");
        when(users.findByIsGuestTrueAndCreationDateBeforeAndIdGreaterThanOrderByIdAsc(
                any(LocalDateTime.class), eq(0L), eq(PageRequest.of(0, 50))))
                .thenReturn(List.of(guest));

        GuestAccountCleanupService cleanup = new GuestAccountCleanupService(users, accounts);
        cleanup.deleteExpiredGuests();

        verify(accounts).deleteAccount("Misafir_expired");
        assertTrue(guest.getId() > 0);
    }
}
