package com.namesa.domain.finance.payment_allocation.dto;

import java.util.UUID;

public record PaymentAllocationResponse(
    UUID id,
    UUID unitId,
    UUID paymentId,
    UUID tabId,
    Long amountCents,
    Long version
) {}
