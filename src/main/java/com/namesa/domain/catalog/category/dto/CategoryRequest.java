package com.namesa.domain.catalog.category.dto;

import java.util.UUID;

public record CategoryRequest(
    UUID unitId,
    String name,
    Integer sortOrder,
    Boolean active
) {}
