package com.namesa.domain.dining.table_invite.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record TableInviteResponse(
    UUID id,
    UUID unitId,
    UUID tableId,
    UUID waiterId,
    OffsetDateTime expiresAt,
    OffsetDateTime revokedAt,
    Long version
) {}
