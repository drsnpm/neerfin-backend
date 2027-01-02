package com.neerfin.backend.review.controller;

import com.neerfin.backend.review.dto.ProductReviewRequest;
import com.neerfin.backend.review.dto.ProductReviewResponse;
import com.neerfin.backend.review.dto.ProductReviewUpdateRequest;
import com.neerfin.backend.review.dto.ReviewEligibilityResponse;
import com.neerfin.backend.review.service.ProductReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/reviews")
@PreAuthorize("hasRole('CUSTOMER')")
@Validated
public class CustomerReviewController {

    private final ProductReviewService reviewService;

    public CustomerReviewController(ProductReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/eligibility")
    public ResponseEntity<ReviewEligibilityResponse> getEligibility(
            @RequestParam @Min(1) Long productId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                reviewService.getEligibility(productId, userDetails.getUsername())
        );
    }

    @PostMapping
    public ResponseEntity<ProductReviewResponse> createReview(
            @Valid @RequestBody ProductReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ProductReviewResponse created = reviewService.createReview(
                request,
                userDetails.getUsername()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ProductReviewResponse> updateReview(
            @PathVariable @Min(1) Long reviewId,
            @Valid @RequestBody ProductReviewUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                reviewService.updateReview(reviewId, request, userDetails.getUsername())
        );
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable @Min(1) Long reviewId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        reviewService.deleteMyReview(reviewId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
