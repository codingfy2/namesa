package com.namesa.domain.service.service_call.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record ServiceCallRequest(
    UUID unitId,
    UUID tableId,
    UUID tabId,
    String type,
    String status,
    UUID assigneeId,
    OffsetDateTime createdAt,
    OffsetDateTime claimedAt,
    OffsetDateTime closedAt
) {}
