package com.neerfin.backend.review.dto;

import java.util.Map;

public record ProductRatingSummaryResponse(
        Double averageRating,
        Long totalReviews,
        Map<Integer, Long> ratingCounts
) {
}
