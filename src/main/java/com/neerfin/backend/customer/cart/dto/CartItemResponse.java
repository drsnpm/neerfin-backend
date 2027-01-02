package com.neerfin.backend.customer.cart.dto;

import com.neerfin.backend.product.enums.SellingType;

import java.math.BigDecimal;

public record CartItemResponse(

        Long cartItemId,

        Long productId,

        String productName,

        SellingType sellingType,

        Long quantity,

        String quantityUnit,

        BigDecimal basePrice,

        BigDecimal originalBasePrice,

        BigDecimal discountAmount,

        BigDecimal cuttingAdditionalPrice,

        BigDecimal baseSubtotal,

        BigDecimal cuttingSubtotal,

        BigDecimal effectiveUnitPrice,

        Long cuttingOptionId,

        String cuttingName,

        BigDecimal subtotal,

        Long minOrderWeightGrams,

        Long weightIncrementGrams,

        Long minFishWeightGrams,

        Long maxFishWeightGrams,

        Long estimatedMinTotalWeightGrams,

        Long estimatedMaxTotalWeightGrams

) {}
