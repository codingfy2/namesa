package com.namesa.domain.access.user.dto;

public record UserRequest(
    String email,
    String password,
    String name,
    Boolean active
) {}
