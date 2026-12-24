package com.namesa.domain.service.service_call;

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

/** Solicitação de atendimento feita para uma mesa ou comanda e atribuível a um atendente. */
@Entity
@Table(name = "service_calls")
@Getter
@Setter
@NoArgsConstructor
public class ServiceCall {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "table_id")
    private UUID tableId;

    @Column(name = "tab_id")
    private UUID tabId;

    @Column(name = "type")
    private String type;

    @Column(name = "status")
    private String status;

    @Column(name = "assignee_id")
    private UUID assigneeId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "claimed_at")
    private OffsetDateTime claimedAt;

    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    @Version
    private Long version;
}
