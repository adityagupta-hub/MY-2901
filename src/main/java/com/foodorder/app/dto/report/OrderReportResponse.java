package com.foodorder.app.dto.report;

import com.foodorder.app.entity.enums.OrderStatus;

import java.util.Map;

public record OrderReportResponse(
        long totalOrders,
        Map<OrderStatus, Long> ordersByStatus,
        String periodStart,
        String periodEnd
) {
}
