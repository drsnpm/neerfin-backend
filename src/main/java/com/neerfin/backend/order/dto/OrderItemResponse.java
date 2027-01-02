package com.neerfin.backend.order.dto;

import com.neerfin.backend.product.enums.SellingType;
import java.math.BigDecimal;

public record OrderItemResponse(
        Long id, Long productId, String productName, String productImageUrl, SellingType sellingType,
        Long quantity, String quantityUnit, BigDecimal baseUnitPrice,
        Long cuttingOptionId, String cuttingName, BigDecimal cuttingPrice,
        BigDecimal effectiveUnitPrice, BigDecimal lineTotal
) {}
