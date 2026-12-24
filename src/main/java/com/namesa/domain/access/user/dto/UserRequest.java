package com.namesa.domain.access.user.dto;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;

public record UserRequest(
    String email,
    String password,
    String name,
    AccountStatus status,
    AccessProfile accessProfile
) {}
