package com.namesa.domain.organization.unit.dto;

import java.util.UUID;

public record UnitRequest(
    UUID groupId,
    String slug,
    String name,
    String cnpj,
    String timezone,
    Boolean active
) {}
