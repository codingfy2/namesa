package com.namesa.domain.service.item_event;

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

/** Acontecimento no atendimento de um item do pedido, com tipo, quantidade e autor. */
@Entity
@Table(name = "item_events")
@Getter
@Setter
@NoArgsConstructor
public class ItemEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "order_item_id")
    private UUID orderItemId;

    @Column(name = "type")
    private String type;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "occurred_at")
    private OffsetDateTime occurredAt;

    @Version
    private Long version;
}
