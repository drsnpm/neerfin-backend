
package com.neerfin.backend.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductImageRequest(

        @NotBlank
        @Size(max = 1000)
        String imageUrl,

        @NotNull
        Boolean isPrimary,

        @NotNull
        @PositiveOrZero
        Integer displayOrder

) {
}
