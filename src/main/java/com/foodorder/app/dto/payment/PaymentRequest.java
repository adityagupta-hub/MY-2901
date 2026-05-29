package com.foodorder.app.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotBlank @Size(max = 50) String paymentMethod
) {
}
