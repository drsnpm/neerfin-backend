
package com.neerfin.backend.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductCuttingOptionResponse(

        Long id,

        Long cuttingTypeId,

        String cuttingTypeName,

        Boolean cuttingTypeActive,

        BigDecimal additionalPrice,

        Boolean isActive,

        Integer displayOrder,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
