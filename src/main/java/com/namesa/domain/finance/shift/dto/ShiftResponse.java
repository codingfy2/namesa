package com.namesa.domain.finance.shift.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record ShiftResponse(
    UUID id,
    UUID unitId,
    UUID operatorId,
    String status,
    Long openingBalanceCents,
    OffsetDateTime openedAt,
    OffsetDateTime closedAt,
    Long version
) {}
