package com.namesa.domain.service.item_event.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record ItemEventResponse(
    UUID id,
    UUID unitId,
    UUID orderItemId,
    String type,
    Integer quantity,
    UUID authorId,
    OffsetDateTime occurredAt,
    Long version
) {}
