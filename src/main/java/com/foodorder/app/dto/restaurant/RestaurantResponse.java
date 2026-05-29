package com.foodorder.app.dto.restaurant;

import com.foodorder.app.entity.Restaurant;

import java.time.Instant;

public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String address,
        String cuisineType,
        boolean active,
        Long ownerId,
        String ownerName,
        Instant createdAt
) {
    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getAddress(),
                restaurant.getCuisineType(),
                restaurant.isActive(),
                restaurant.getOwner().getId(),
                restaurant.getOwner().getFullName(),
                restaurant.getCreatedAt());
    }
}
