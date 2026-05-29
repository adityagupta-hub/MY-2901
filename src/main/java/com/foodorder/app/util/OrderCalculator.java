package com.foodorder.app.util;

import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.OrderItem;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class OrderCalculator {

    private OrderCalculator() {
    }

    public static BigDecimal lineTotal(MenuItem menuItem, int quantity) {
        return menuItem.getPrice()
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal orderTotal(java.util.List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
