package com.neerfin.backend.customer.wishlist.dto;

import com.neerfin.backend.product.enums.SellingType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WishlistItemResponse(
        Long wishlistItemId,
        Long productId,
        Long categoryId,
        String categoryName,
        String productName,
        SellingType sellingType,
        BigDecimal pricePerKg,
        BigDecimal originalPricePerKg,
        BigDecimal pricePerFish,
        BigDecimal originalPricePerFish,
        Integer discountPercentage,
        Double averageRating,
        Long reviewCount,
        String primaryImageUrl,
        Boolean isAvailable,
        Boolean isActive,
        LocalDateTime addedAt
) {
}
