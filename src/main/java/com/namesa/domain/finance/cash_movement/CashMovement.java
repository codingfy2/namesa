package com.namesa.domain.finance.cash_movement;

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

/** Entrada ou saída de dinheiro registrada no caixa de um turno, com motivo e autor. */
@Entity
@Table(name = "cash_movements")
@Getter
@Setter
@NoArgsConstructor
public class CashMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "shift_id")
    private UUID shiftId;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "type")
    private String type;

    @Column(name = "amount_cents")
    private Long amountCents;

    @Column(name = "reason")
    private String reason;

    @Column(name = "occurred_at")
    private OffsetDateTime occurredAt;

    @Version
    private Long version;
}
