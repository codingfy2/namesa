package com.namesa.domain.platform.subscription_charge;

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

/** Cobrança de um período da assinatura da plataforma, com valor e vencimento. */
@Entity
@Table(name = "subscription_charges")
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionCharge {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "subscription_id")
    private UUID subscriptionId;

    @Column(name = "period")
    private String period;

    @Column(name = "amount_cents")
    private Long amountCents;

    @Column(name = "status")
    private String status;

    @Column(name = "due_at")
    private OffsetDateTime dueAt;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @Version
    private Long version;
}
