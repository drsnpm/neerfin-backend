
package com.neerfin.backend.product.browsing.dto;

import java.math.BigDecimal;

public record ProductBrowseCuttingOptionResponse(

        Long id,

        Long cuttingTypeId,

        String cuttingTypeName,

        BigDecimal additionalPrice,

        Integer displayOrder

) {
}
