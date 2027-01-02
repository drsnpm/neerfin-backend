package com.neerfin.backend.review.dto;

import java.util.List;

public record AdminReviewPageResponse(
        List<AdminProductReviewResponse> reviews,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
