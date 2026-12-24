package com.namesa.repositories;

import com.namesa.domain.access.user_session.UserSession;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {
    Optional<UserSession> findByTokenHash(String tokenHash);

    void deleteAllByUserId(UUID userId);
}
