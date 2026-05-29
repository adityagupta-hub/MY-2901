package com.foodorder.app.util;

import com.foodorder.app.entity.MenuItem;
import com.foodorder.app.entity.OrderItem;
import com.foodorder.app.entity.Restaurant;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderCalculatorTest {

    @Test
    void calculatesLineAndOrderTotals() {
        MenuItem menuItem = MenuItem.builder()
                .name("Burger")
                .price(new BigDecimal("10.00"))
                .restaurant(Restaurant.builder().name("Test").address("Addr").build())
                .build();
        OrderItem item = OrderItem.builder()
                .menuItem(menuItem)
                .quantity(2)
                .unitPrice(menuItem.getPrice())
                .lineTotal(OrderCalculator.lineTotal(menuItem, 2))
                .build();
        assertThat(OrderCalculator.orderTotal(List.of(item)))
                .isEqualByComparingTo(new BigDecimal("20.00"));
    }
}
