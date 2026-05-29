package com.foodorder.app.dto.user;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 100) String fullName,
        @Size(max = 20) String phone,
        Boolean active
) {
}
