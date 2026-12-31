package com.neerfin.backend.customer.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemAddRequest(

        @NotNull
        @Positive
        Long productId,

        @NotNull
        @Positive
        Long quantity,

        @Positive
        Long cuttingOptionId

) {}
