package com.namesa.domain.ordering.item_quantity_state;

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

/** Quantidade de um item de pedido em determinado estado do atendimento. */
@Entity
@Table(name = "item_quantity_states")
@Getter
@Setter
@NoArgsConstructor
public class ItemQuantityState {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "order_item_id")
    private UUID orderItemId;

    @Column(name = "state")
    private String state;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "changed_at")
    private OffsetDateTime changedAt;

    @Column(name = "author_id")
    private UUID authorId;

    @Version
    private Long version;
}
