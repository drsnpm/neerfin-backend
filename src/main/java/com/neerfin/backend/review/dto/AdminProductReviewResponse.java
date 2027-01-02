package com.neerfin.backend.review.dto;

import java.time.LocalDateTime;

public record AdminProductReviewResponse(
        Long id,
        Long productId,
        String productName,
        Long customerId,
        String customerName,
        String customerMobile,
        Short rating,
        String comment,
        Boolean verifiedPurchase,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
