package com.namesa.domain.ordering.customer_order.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CustomerOrderResponse(
    UUID id,
    UUID unitId,
    UUID tabId,
    String status,
    OffsetDateTime createdAt,
    Long version
) {}
