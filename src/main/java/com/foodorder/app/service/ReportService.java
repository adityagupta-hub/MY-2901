package com.foodorder.app.service;

import com.foodorder.app.dto.report.OrderReportResponse;
import com.foodorder.app.dto.report.RevenueReportResponse;
import com.foodorder.app.entity.enums.OrderStatus;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.util.DateRangeParser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;

    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
    @Transactional(readOnly = true)
    public OrderReportResponse getOrderReport(String startDate, String endDate) {
        Instant from = DateRangeParser.parseStartDate(startDate);
        Instant to = DateRangeParser.parseEndDate(endDate);
        long total = orderRepository.countOrdersInDateRange(from, to);
        Map<OrderStatus, Long> byStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            byStatus.put(status, orderRepository.countByStatus(status));
        }
        return new OrderReportResponse(total, byStatus, startDate, endDate);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport(String startDate, String endDate) {
        Instant from = DateRangeParser.parseStartDate(startDate);
        Instant to = DateRangeParser.parseEndDate(endDate);
        BigDecimal revenue = orderRepository.sumRevenueByStatusAndDateRange(OrderStatus.DELIVERED, from, to);
        long completed = orderRepository.countByStatus(OrderStatus.DELIVERED);
        return new RevenueReportResponse(revenue, completed, startDate, endDate);
    }
}
