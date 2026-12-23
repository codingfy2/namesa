package com.namesa.domain.ordering.item_quantity_state.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record ItemQuantityStateRequest(
    UUID unitId,
    UUID orderItemId,
    String state,
    Integer quantity,
    OffsetDateTime changedAt,
    UUID authorId
) {}
