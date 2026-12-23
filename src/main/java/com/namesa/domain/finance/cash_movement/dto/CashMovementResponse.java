package com.namesa.domain.finance.cash_movement.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CashMovementResponse(
    UUID id,
    UUID unitId,
    UUID shiftId,
    UUID authorId,
    String type,
    Long amountCents,
    String reason,
    OffsetDateTime occurredAt,
    Long version
) {}
