package com.namesa.domain.finance.payment.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record PaymentResponse(
    UUID id,
    UUID unitId,
    UUID shiftId,
    UUID registrarId,
    Long totalCents,
    String idempotencyKey,
    OffsetDateTime createdAt,
    Long version
) {}
