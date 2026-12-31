
package com.neerfin.backend.product.dto;

import java.time.LocalDateTime;

public record ProductImageResponse(

        Long id,

        String imageUrl,

        Boolean isPrimary,

        Integer displayOrder,

        LocalDateTime createdAt

) {
}
