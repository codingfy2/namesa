package com.namesa.domain.organization.unit.dto;

import com.namesa.domain.access.user.AccountStatus;
import java.util.UUID;

public record UnitEmployeeResponse(UUID id, String name, String email, AccountStatus status) {}
