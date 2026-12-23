package com.namesa.domain.dining.tab_transfer.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record TabTransferResponse(
    UUID id,
    UUID unitId,
    UUID tabId,
    UUID fromOccupancyId,
    UUID toOccupancyId,
    UUID authorId,
    OffsetDateTime occurredAt,
    Long version
) {}
