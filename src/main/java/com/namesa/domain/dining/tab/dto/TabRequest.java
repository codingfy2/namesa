package com.namesa.domain.dining.tab.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record TabRequest(
    UUID unitId,
    UUID occupancyId,
    String customerName,
    UUID originWaiterId,
    String status,
    OffsetDateTime openedAt,
    OffsetDateTime closedAt
) {}
