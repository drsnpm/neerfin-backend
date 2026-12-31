package com.neerfin.backend.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderCreateRequest(

        @NotNull(message = "Address ID is required.")
        @Positive(message = "Address ID must be positive.")
        Long addressId

) {
}