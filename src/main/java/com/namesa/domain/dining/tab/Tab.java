package com.namesa.domain.dining.tab;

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

/** Comanda de um cliente durante a ocupação de uma mesa, à qual são ligados pedidos. */
@Entity
@Table(name = "tabs")
@Getter
@Setter
@NoArgsConstructor
public class Tab {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "occupancy_id")
    private UUID occupancyId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "origin_waiter_id")
    private UUID originWaiterId;

    @Column(name = "status")
    private String status;

    @Column(name = "opened_at")
    private OffsetDateTime openedAt;

    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    @Version
    private Long version;
}
