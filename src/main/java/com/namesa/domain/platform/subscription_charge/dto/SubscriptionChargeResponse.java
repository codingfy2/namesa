package com.namesa.domain.platform.subscription_charge.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record SubscriptionChargeResponse(
    UUID id,
    UUID unitId,
    UUID subscriptionId,
    String period,
    Long amountCents,
    String status,
    OffsetDateTime dueAt,
    OffsetDateTime paidAt,
    Long version
) {}
