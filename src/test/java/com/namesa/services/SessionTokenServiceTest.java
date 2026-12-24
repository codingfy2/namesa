package com.namesa.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.dto.LoginRequest;
import com.namesa.domain.access.user_session.UserSession;
import com.namesa.repositories.UserRepository;
import com.namesa.repositories.UserSessionRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class SessionTokenServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final UserSessionRepository sessions = mock(UserSessionRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SessionTokenService service = new SessionTokenService(users, sessions, encoder);

    @Test
    void loginStoresOnlyTokenHashAndCanAuthenticateIt() {
        User user = activeUser();
        when(users.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(user));
        when(users.findById(user.getId())).thenReturn(Optional.of(user));

        String token = service.login(new LoginRequest("ADMIN@EXAMPLE.COM", "password"));

        ArgumentCaptor<UserSession> captor = ArgumentCaptor.forClass(UserSession.class);
        verify(sessions).save(captor.capture());
        UserSession stored = captor.getValue();
        assertNotEquals(token, stored.getTokenHash());
        assertTrue(stored.getExpiresAt().isAfter(OffsetDateTime.now(ZoneOffset.UTC)));
        when(sessions.findByTokenHash(stored.getTokenHash())).thenReturn(Optional.of(stored));
        assertTrue(service.authenticate(token).isPresent());

        stored.setRevokedAt(OffsetDateTime.now(ZoneOffset.UTC));
        assertFalse(service.authenticate(token).isPresent());
        stored.setRevokedAt(null);
        stored.setExpiresAt(OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(1));
        assertFalse(service.authenticate(token).isPresent());
    }

    @Test
    void inactiveUserOrWrongPasswordCannotLogin() {
        User user = activeUser();
        when(users.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(user));
        assertThrows(BadCredentialsException.class,
            () -> service.login(new LoginRequest("admin@example.com", "wrong")));
        user.setStatus(AccountStatus.INACTIVE);
        assertThrows(BadCredentialsException.class,
            () -> service.login(new LoginRequest("admin@example.com", "password")));
    }

    private User activeUser() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setStatus(AccountStatus.ACTIVE);
        user.setPasswordHash(encoder.encode("password"));
        return user;
    }
}
