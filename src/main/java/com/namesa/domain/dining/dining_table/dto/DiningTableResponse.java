package com.namesa.domain.dining.dining_table.dto;

import java.util.UUID;

public record DiningTableResponse(
    UUID id,
    UUID unitId,
    String label,
    Boolean active,
    Long version
) {}
