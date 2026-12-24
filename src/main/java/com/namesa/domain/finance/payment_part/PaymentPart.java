package com.namesa.domain.finance.payment_part;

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

/** Parcela de um pagamento feita por uma forma específica, como dinheiro ou cartão. */
@Entity
@Table(name = "payment_parts")
@Getter
@Setter
@NoArgsConstructor
public class PaymentPart {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "method")
    private String method;

    @Column(name = "amount_cents")
    private Long amountCents;

    @Version
    private Long version;
}
