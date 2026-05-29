package com.foodorder.app.service;

import com.foodorder.app.dto.payment.PaymentRequest;
import com.foodorder.app.dto.payment.PaymentResponse;
import com.foodorder.app.entity.Order;
import com.foodorder.app.entity.Payment;
import com.foodorder.app.entity.enums.OrderStatus;
import com.foodorder.app.entity.enums.PaymentStatus;
import com.foodorder.app.exception.BadRequestException;
import com.foodorder.app.exception.ResourceNotFoundException;
import com.foodorder.app.repository.OrderRepository;
import com.foodorder.app.repository.PaymentRepository;
import com.foodorder.app.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodorder.app.util.TransactionReferenceGenerator;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public PaymentResponse processPayment(Long orderId, PaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getCustomer().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new BadRequestException("Not authorized to pay for this order");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot pay for cancelled order");
        }
        paymentRepository.findByOrderId(orderId).ifPresent(p -> {
            throw new BadRequestException("Payment already exists for order");
        });

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .status(PaymentStatus.PROCESSING)
                .paymentMethod(request.paymentMethod())
                .build();
        payment = paymentRepository.save(payment);

        // Mock payment gateway — always succeeds after processing
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionReference(TransactionReferenceGenerator.mockReference());
        payment = paymentRepository.save(payment);

        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        }

        return PaymentResponse.from(payment);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + orderId));
        return PaymentResponse.from(payment);
    }
}
