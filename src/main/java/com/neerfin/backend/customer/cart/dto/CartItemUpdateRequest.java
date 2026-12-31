package com.neerfin.backend.customer.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemUpdateRequest(

        @NotNull
        @Positive
        Long quantity,

        @Positive
        Long cuttingOptionId

) {}
