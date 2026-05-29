package com.foodorder.app.dto.notification;

import com.foodorder.app.entity.enums.OrderStatus;

import java.time.Instant;

public record OrderStatusNotification(
        Long orderId,
        OrderStatus status,
        String message,
        Instant timestamp
) {
    public static OrderStatusNotification of(Long orderId, OrderStatus status) {
        return new OrderStatusNotification(
                orderId,
                status,
                "Order status updated to " + status,
                Instant.now());
    }
}
