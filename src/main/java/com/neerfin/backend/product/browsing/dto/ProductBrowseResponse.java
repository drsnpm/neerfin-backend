package com.neerfin.backend.product.browsing.dto;

import com.neerfin.backend.product.enums.SellingType;

import java.math.BigDecimal;
import java.util.List;

public record ProductBrowseResponse(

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

        Double averageRating,

        Long reviewCount,

        Long minOrderWeightGrams,

        Long weightIncrementGrams,

        Long minFishWeightGrams,

        Long maxFishWeightGrams,

        List<ProductBrowseImageResponse> images,

        List<ProductBrowseCuttingOptionResponse> cuttingOptions

) {
}
