package com.neerfin.backend.product.dto;

import com.neerfin.backend.product.enums.SellingType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record ProductCreateRequest(

        @NotNull
        @Positive
        Long categoryId,

        @NotBlank
        @Size(max = 150)
        String name,

        @Size(max = 5000)
        String description,

        @NotNull
        SellingType sellingType,

        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal pricePerKg,

        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal originalPricePerKg,

        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal pricePerFish,

        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal originalPricePerFish,

        @Positive
        Long minOrderWeightGrams,

        @Positive
        Long weightIncrementGrams,

        @Positive
        Long minFishWeightGrams,

        @Positive
        Long maxFishWeightGrams,

        @NotEmpty
        List<@Valid ProductImageRequest> images,

        @NotNull
        List<@Valid ProductCuttingOptionRequest> cuttingOptions

) {
}
