package com.namesa.domain.organization.unit.dto;

import java.util.UUID;

public record UnitResponse(
    UUID id,
    UUID groupId,
    String slug,
    String name,
    String cnpj,
    String timezone,
    Boolean active,
    Long version
) {}
