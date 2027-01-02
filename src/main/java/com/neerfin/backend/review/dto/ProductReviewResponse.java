package com.neerfin.backend.review.dto;

import java.time.LocalDateTime;

public record ProductReviewResponse(
        Long id,
        Long productId,
        String customerName,
        Short rating,
        String comment,
        Boolean verifiedPurchase,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
