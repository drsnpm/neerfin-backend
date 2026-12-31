
package com.neerfin.backend.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductCuttingOptionRequest(

        @NotNull
        @Positive
        Long cuttingTypeId,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal additionalPrice,

        @NotNull
        @PositiveOrZero
        Integer displayOrder

) {
}
