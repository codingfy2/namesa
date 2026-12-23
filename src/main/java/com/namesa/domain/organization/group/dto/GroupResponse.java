package com.namesa.domain.organization.group.dto;

import java.util.UUID;

public record GroupResponse(
    UUID id,
    String name,
    Boolean active,
    Long version
) {}
