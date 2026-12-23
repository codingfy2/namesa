package com.namesa.domain.ordering.order_item.dto;

import java.util.UUID;

public record OrderItemResponse(
    UUID id,
    UUID unitId,
    UUID orderId,
    UUID productId,
    String productName,
    Long unitPriceCents,
    Integer quantity,
    String note,
    Long version
) {}
