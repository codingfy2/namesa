package com.namesa.domain.dining.occupancy.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record OccupancyResponse(
    UUID id,
    UUID unitId,
    UUID tableId,
    OffsetDateTime openedAt,
    OffsetDateTime closedAt,
    Long version
) {}
