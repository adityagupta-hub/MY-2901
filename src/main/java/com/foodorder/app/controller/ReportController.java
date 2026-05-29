package com.foodorder.app.controller;

import com.foodorder.app.dto.report.OrderReportResponse;
import com.foodorder.app.dto.report.RevenueReportResponse;
import com.foodorder.app.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reporting", description = "Order and revenue reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/orders")
    @Operation(summary = "Order volume report")
    public OrderReportResponse orderReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return reportService.getOrderReport(startDate, endDate);
    }

    @GetMapping("/revenue")
    @Operation(summary = "Revenue report (admin)")
    public RevenueReportResponse revenueReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return reportService.getRevenueReport(startDate, endDate);
    }
}
