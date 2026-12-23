package com.namesa.domain.platform.subscription.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record SubscriptionRequest(
    UUID unitId,
    String status,
    OffsetDateTime startedAt,
    OffsetDateTime endedAt
) {}
