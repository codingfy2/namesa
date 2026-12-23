package com.namesa.domain.ordering.item_quantity_state.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record ItemQuantityStateResponse(
    UUID id,
    UUID unitId,
    UUID orderItemId,
    String state,
    Integer quantity,
    OffsetDateTime changedAt,
    UUID authorId,
    Long version
) {}
