package com.namesa.domain.organization.group.dto;

import java.util.UUID;

public record GroupRequest(
    String name,
    Boolean active
) {}
