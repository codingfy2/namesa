package com.namesa.domain.finance.refund.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record RefundRequest(
    UUID unitId,
    UUID paymentId,
    UUID authorId,
    Long amountCents,
    String reason,
    OffsetDateTime createdAt
) {}
