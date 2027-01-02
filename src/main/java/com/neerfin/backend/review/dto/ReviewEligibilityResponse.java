package com.neerfin.backend.review.dto;

public record ReviewEligibilityResponse(
        boolean canReview,
        boolean hasDeliveredOrder,
        boolean hasReviewed,
        ProductReviewResponse myReview
) {
}
