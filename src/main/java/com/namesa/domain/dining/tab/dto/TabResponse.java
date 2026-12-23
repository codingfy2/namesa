package com.namesa.domain.dining.tab.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record TabResponse(
    UUID id,
    UUID unitId,
    UUID occupancyId,
    String customerName,
    UUID originWaiterId,
    String status,
    OffsetDateTime openedAt,
    OffsetDateTime closedAt,
    Long version
) {}
