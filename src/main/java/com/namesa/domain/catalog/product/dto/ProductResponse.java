package com.namesa.domain.catalog.product.dto;

import java.util.UUID;

public record ProductResponse(
    UUID id,
    UUID unitId,
    UUID categoryId,
    String sku,
    String name,
    String description,
    Long priceCents,
    Long promoPriceCents,
    String photoKey,
    Integer sortOrder,
    Boolean featured,
    Boolean published,
    Boolean available,
    Long version
) {}
