package com.neerfin.backend.review.dto;

import java.util.List;

public record ProductReviewPageResponse(
        ProductRatingSummaryResponse summary,
        List<ProductReviewResponse> reviews,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
