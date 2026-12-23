package com.namesa.domain.access.user_unit_role.dto;

import java.util.UUID;

public record UserUnitRoleResponse(
    UUID id,
    UUID unitId,
    UUID userId,
    String role,
    Boolean active,
    Long version
) {}
