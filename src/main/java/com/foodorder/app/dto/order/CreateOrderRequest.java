package com.foodorder.app.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull Long restaurantId,
        @NotEmpty List<@Valid OrderItemRequest> items,
        @NotBlank @Size(max = 500) String deliveryAddress,
        @Size(max = 500) String notes
) {
}
