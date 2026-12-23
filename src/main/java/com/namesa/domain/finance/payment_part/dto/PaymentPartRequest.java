package com.namesa.domain.finance.payment_part.dto;

import java.util.UUID;

public record PaymentPartRequest(
    UUID unitId,
    UUID paymentId,
    String method,
    Long amountCents
) {}
