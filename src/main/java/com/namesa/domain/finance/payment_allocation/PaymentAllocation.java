package com.namesa.domain.finance.payment_allocation;

import java.util.UUID;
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

/** Parte de um pagamento destinada a abater o valor de uma comanda específica. */
@Entity
@Table(name = "payment_allocations")
@Getter
@Setter
@NoArgsConstructor
public class PaymentAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "tab_id")
    private UUID tabId;

    @Column(name = "amount_cents")
    private Long amountCents;

    @Version
    private Long version;
}
