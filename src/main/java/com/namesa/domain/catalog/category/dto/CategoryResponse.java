package com.namesa.domain.catalog.category.dto;

import java.util.UUID;

public record CategoryResponse(
    UUID id,
    UUID unitId,
    String name,
    Integer sortOrder,
    Boolean active,
    Long version
) {}
