package com.foodorder.app.controller;

import com.foodorder.app.dto.payment.PaymentRequest;
import com.foodorder.app.dto.payment.PaymentResponse;
import com.foodorder.app.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Payments", description = "Mock payment processing")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Process mock payment for order")
    public PaymentResponse process(@PathVariable Long orderId, @Valid @RequestBody PaymentRequest request) {
        return paymentService.processPayment(orderId, request);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get payment status for order")
    public PaymentResponse getByOrder(@PathVariable Long orderId) {
        return paymentService.getPaymentByOrder(orderId);
    }
}
