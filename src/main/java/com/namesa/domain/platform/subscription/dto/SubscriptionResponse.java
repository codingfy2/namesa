package com.namesa.domain.platform.subscription.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record SubscriptionResponse(
    UUID id,
    UUID unitId,
    String status,
    OffsetDateTime startedAt,
    OffsetDateTime endedAt,
    Long version
) {}
