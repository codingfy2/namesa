package com.namesa.domain.dining.occupancy.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record OccupancyRequest(
    UUID unitId,
    UUID tableId,
    OffsetDateTime openedAt,
    OffsetDateTime closedAt
) {}
