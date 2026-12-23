package com.namesa.domain.audit.audit_event.dto;

import java.util.UUID;
import java.time.OffsetDateTime;

public record AuditEventResponse(
    UUID id,
    UUID unitId,
    UUID authorId,
    UUID sessionId,
    String operation,
    String referenceType,
    UUID referenceId,
    String changesJson,
    OffsetDateTime occurredAt,
    Long version
) {}
