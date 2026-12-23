package com.namesa.domain.platform.subscription_charge.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record SubscriptionChargeRequest(
    UUID unitId,
    UUID subscriptionId,
    String period,
    Long amountCents,
    String status,
    OffsetDateTime dueAt,
    OffsetDateTime paidAt
) {}
