package com.namesa.domain.finance.cash_movement.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CashMovementRequest(
    UUID unitId,
    UUID shiftId,
    UUID authorId,
    String type,
    Long amountCents,
    String reason,
    OffsetDateTime occurredAt
) {}
