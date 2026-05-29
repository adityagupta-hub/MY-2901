package com.foodorder.app.dto.menu;

import com.foodorder.app.entity.MenuItem;

import java.math.BigDecimal;
import java.time.Instant;

public record MenuItemResponse(
        Long id,
        Long restaurantId,
        String name,
        String description,
        BigDecimal price,
        String category,
        boolean available,
        Instant createdAt
) {
    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getRestaurant().getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getCategory(),
                item.isAvailable(),
                item.getCreatedAt());
    }
}
