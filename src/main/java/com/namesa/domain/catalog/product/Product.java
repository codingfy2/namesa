package com.namesa.domain.catalog.product;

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

/** Item oferecido no cardápio, com preço, descrição e disponibilidade. */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "sku")
    private String sku;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "price_cents")
    private Long priceCents;

    @Column(name = "promo_price_cents")
    private Long promoPriceCents;

    @Column(name = "photo_key")
    private String photoKey;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "featured")
    private Boolean featured;

    @Column(name = "published")
    private Boolean published;

    @Column(name = "available")
    private Boolean available;

    @Version
    private Long version;
}
