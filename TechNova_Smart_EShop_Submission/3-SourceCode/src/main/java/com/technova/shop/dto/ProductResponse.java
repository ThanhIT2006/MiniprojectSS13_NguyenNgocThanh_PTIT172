package com.technova.shop.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String category,
        BigDecimal price,
        int stockQuantity,
        String description,
        boolean active
) {
}
