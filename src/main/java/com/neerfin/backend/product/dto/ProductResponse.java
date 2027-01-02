package com.neerfin.backend.product.dto;

import com.neerfin.backend.product.enums.SellingType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(

        Long id,

        Long categoryId,

        String categoryName,

        String name,

        String description,

        SellingType sellingType,

        BigDecimal pricePerKg,

        BigDecimal originalPricePerKg,

        BigDecimal pricePerFish,

        BigDecimal originalPricePerFish,

        Integer discountPercentage,

        Long minOrderWeightGrams,

        Long weightIncrementGrams,

        Long minFishWeightGrams,

        Long maxFishWeightGrams,

        Long stockWeightGrams,

        Long stockFishCount,

        Boolean isAvailable,

        Boolean isActive,

        List<ProductImageResponse> images,

        List<ProductCuttingOptionResponse> cuttingOptions,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
