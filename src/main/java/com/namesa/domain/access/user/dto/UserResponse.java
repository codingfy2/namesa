package com.namesa.domain.access.user.dto;

import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String name,
    Boolean active,
    Long version
) {}
