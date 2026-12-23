package com.namesa.domain.access.user_session.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record UserSessionRequest(
    UUID unitId,
    UUID userId,
    UUID tabId,
    OffsetDateTime expiresAt,
    OffsetDateTime revokedAt
) {}
