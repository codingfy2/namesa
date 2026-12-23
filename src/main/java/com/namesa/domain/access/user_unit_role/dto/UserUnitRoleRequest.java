package com.namesa.domain.access.user_unit_role.dto;

import java.util.UUID;

public record UserUnitRoleRequest(
    UUID unitId,
    UUID userId,
    String role,
    Boolean active
) {}
