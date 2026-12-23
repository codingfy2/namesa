package com.namesa.domain.dining.tab_transfer.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record TabTransferRequest(
    UUID unitId,
    UUID tabId,
    UUID fromOccupancyId,
    UUID toOccupancyId,
    UUID authorId,
    OffsetDateTime occurredAt
) {}
