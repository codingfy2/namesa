package com.namesa.domain.access.user.dto;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String name,
    AccountStatus status,
    AccessProfile accessProfile,
    UUID groupId,
    UUID unitId,
    Long version
) {}
