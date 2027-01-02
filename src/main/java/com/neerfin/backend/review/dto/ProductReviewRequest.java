package com.neerfin.backend.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductReviewRequest(

        @NotNull(message = "Product ID is required.")
        @Positive(message = "Invalid product ID.")
        Long productId,

        @NotNull(message = "Please select a rating between 1 and 5.")
        @Min(value = 1, message = "Rating must be at least 1 star.")
        @Max(value = 5, message = "Rating cannot exceed 5 stars.")
        Short rating,

        @Size(max = 1000, message = "Review text cannot exceed 1000 characters.")
        String comment

) {
}
