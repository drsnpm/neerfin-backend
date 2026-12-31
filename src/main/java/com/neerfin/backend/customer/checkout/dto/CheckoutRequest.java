package com.neerfin.backend.customer.checkout.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CheckoutRequest(

        @NotNull(message = "Address ID is required.")
        @Positive(message = "Address ID must be positive.")
        Long addressId

) {
}