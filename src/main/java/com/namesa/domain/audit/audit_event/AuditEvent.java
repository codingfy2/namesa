package com.namesa.domain.audit.audit_event;

import java.util.UUID;
import java.time.OffsetDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Registro de uma alteração feita no sistema, com autor, operação e dados afetados. */
@Entity
@Table(name = "audit_events")
@Getter
@Setter
@NoArgsConstructor
public class AuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "operation")
    private String operation;

    @Column(name = "reference_type")
    private String referenceType;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "changes_json")
    private String changesJson;

    @Column(name = "occurred_at")
    private OffsetDateTime occurredAt;

    @Version
    private Long version;
}
