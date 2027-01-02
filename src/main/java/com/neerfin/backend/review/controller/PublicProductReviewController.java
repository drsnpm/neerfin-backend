package com.neerfin.backend.review.controller;

import com.neerfin.backend.review.dto.ProductReviewPageResponse;
import com.neerfin.backend.review.service.ProductReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
@Validated
public class PublicProductReviewController {

    private final ProductReviewService reviewService;

    public PublicProductReviewController(ProductReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public ResponseEntity<ProductReviewPageResponse> getProductReviews(
            @PathVariable @Min(1) Long productId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size
    ) {
        return ResponseEntity.ok(reviewService.getProductReviews(productId, page, size));
    }
}
