package com.namesa.domain.finance.payment_allocation.dto;

import java.util.UUID;

public record PaymentAllocationRequest(
    UUID unitId,
    UUID paymentId,
    UUID tabId,
    Long amountCents
) {}
