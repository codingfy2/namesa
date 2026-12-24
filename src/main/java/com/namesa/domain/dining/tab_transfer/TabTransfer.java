package com.namesa.domain.dining.tab_transfer;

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

/** Registro da transferência de uma comanda de uma ocupação de mesa para outra. */
@Entity
@Table(name = "tab_transfers")
@Getter
@Setter
@NoArgsConstructor
public class TabTransfer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "tab_id")
    private UUID tabId;

    @Column(name = "from_occupancy_id")
    private UUID fromOccupancyId;

    @Column(name = "to_occupancy_id")
    private UUID toOccupancyId;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "occurred_at")
    private OffsetDateTime occurredAt;

    @Version
    private Long version;
}
