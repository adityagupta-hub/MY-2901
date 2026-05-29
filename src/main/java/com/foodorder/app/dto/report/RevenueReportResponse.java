package com.foodorder.app.dto.report;

import java.math.BigDecimal;

public record RevenueReportResponse(
        BigDecimal totalRevenue,
        long completedOrders,
        String periodStart,
        String periodEnd
) {
}
