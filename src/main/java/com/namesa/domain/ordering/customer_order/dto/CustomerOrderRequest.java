package com.namesa.domain.ordering.customer_order.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record CustomerOrderRequest(
    UUID unitId,
    UUID tabId,
    String status,
    OffsetDateTime createdAt
) {}
