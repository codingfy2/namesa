package com.namesa.services;

import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.dto.LoginRequest;
import com.namesa.domain.access.user_session.UserSession;
import com.namesa.repositories.UserRepository;
import com.namesa.repositories.UserSessionRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionTokenService {
    public static final String COOKIE_NAME = "namesa_session";
    public static final long EXPIRATION_SECONDS = 12 * 60 * 60;

    private final UserRepository users;
    private final UserSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public SessionTokenService(UserRepository users, UserSessionRepository sessions, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String login(LoginRequest request) {
        if (request == null || request.email() == null || request.password() == null) {
            throw new BadCredentialsException("Credenciais inválidas");
        }
        User user = users.findByEmailIgnoreCase(request.email().trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));
        if (user.getStatus() != AccountStatus.ACTIVE
            || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        UserSession session = new UserSession();
        session.setUserId(user.getId());
        session.setTokenHash(hash(token));
        session.setExpiresAt(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(EXPIRATION_SECONDS));
        sessions.save(session);
        return token;
    }

    @Transactional(readOnly = true)
    public Optional<User> authenticate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return sessions.findByTokenHash(hash(token))
            .filter(session -> session.getRevokedAt() == null)
            .filter(session -> session.getExpiresAt() != null
                && session.getExpiresAt().isAfter(OffsetDateTime.now(ZoneOffset.UTC)))
            .flatMap(session -> users.findById(session.getUserId()))
            .filter(user -> user.getStatus() == AccountStatus.ACTIVE);
    }

    @Transactional
    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        sessions.findByTokenHash(hash(token)).ifPresent(session -> {
            session.setRevokedAt(OffsetDateTime.now(ZoneOffset.UTC));
            sessions.save(session);
        });
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
