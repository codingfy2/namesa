package com.namesa.domain.organization.group.dto;

import com.namesa.domain.access.user.AccountStatus;
import java.util.UUID;

public record GroupOwnerResponse(UUID id, String name, String email, AccountStatus status) {}
