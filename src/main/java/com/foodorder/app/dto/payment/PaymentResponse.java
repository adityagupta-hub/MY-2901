package com.foodorder.app.dto.payment;

import com.foodorder.app.entity.Payment;
import com.foodorder.app.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String transactionReference,
        String paymentMethod,
        Instant createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionReference(),
                payment.getPaymentMethod(),
                payment.getCreatedAt());
    }
}
