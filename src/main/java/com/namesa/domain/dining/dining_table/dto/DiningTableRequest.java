package com.namesa.domain.dining.dining_table.dto;

import java.util.UUID;

public record DiningTableRequest(
    UUID unitId,
    String label,
    Boolean active
) {}
