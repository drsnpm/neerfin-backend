package com.neerfin.backend.customer.cart.mapper;

import com.neerfin.backend.customer.cart.dto.CartItemResponse;
import com.neerfin.backend.customer.cart.dto.CartResponse;
import com.neerfin.backend.customer.cart.entity.Cart;
import com.neerfin.backend.customer.cart.entity.CartItem;
import com.neerfin.backend.product.pricing.ProductPricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class CartMapper {

    private CartMapper() {}

    public static CartResponse toResponse(
            Cart cart,
            List<CartItem> cartItems
    ) {

        List<CartItemResponse> items = cartItems.stream()
                .map(CartMapper::toItemResponse)
                .toList();

        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getCustomer().getId(),
                items.size(),
                subtotal.setScale(2, RoundingMode.HALF_UP),
                items,
                cart.getCreatedAt(),
                cart.getUpdatedAt()
        );
    }

    private static CartItemResponse toItemResponse(CartItem item) {

        var product = item.getProduct();
        var cutting = item.getCuttingOption();
        var sellingType = product.getSellingType();

        BigDecimal basePrice;
        BigDecimal originalBasePrice = ProductPricing.resolveOriginalUnitPrice(product);
        BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal cuttingPrice = cutting != null
                ? cutting.getAdditionalPrice()
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal baseSubtotal;
        BigDecimal effectiveUnitPrice;
        BigDecimal subtotal;

        Long minTotalWeight = null;
        Long maxTotalWeight = null;

        Long cuttingOptionId = cutting != null ? cutting.getId() : null;
        String cuttingName = cutting != null ? cutting.getCuttingType().getName() : null;

        if (sellingType.isWeightBased()) {

            basePrice = product.getPricePerKg();

            effectiveUnitPrice = basePrice.add(cuttingPrice);

            baseSubtotal = basePrice
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .divide(
                            BigDecimal.valueOf(1000),
                            2,
                            RoundingMode.HALF_UP
                    );

            if (originalBasePrice != null) {
                BigDecimal originalBaseSubtotal = originalBasePrice
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                        .divide(
                                BigDecimal.valueOf(1000),
                                2,
                                RoundingMode.HALF_UP
                        );
                discountAmount = originalBaseSubtotal.subtract(baseSubtotal).max(BigDecimal.ZERO);
            }

            subtotal = effectiveUnitPrice
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .divide(
                            BigDecimal.valueOf(1000),
                            2,
                            RoundingMode.HALF_UP
                    );

        } else {

            basePrice = product.getPricePerFish();

            effectiveUnitPrice = basePrice.add(cuttingPrice);
            baseSubtotal = basePrice
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            if (originalBasePrice != null) {
                BigDecimal originalBaseSubtotal = originalBasePrice
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP);
                discountAmount = originalBaseSubtotal.subtract(baseSubtotal).max(BigDecimal.ZERO);
            }

            subtotal = effectiveUnitPrice.multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            if (product.getMinFishWeightGrams() != null) {

                minTotalWeight = Math.multiplyExact(
                        product.getMinFishWeightGrams(),
                        item.getQuantity()
                );
            }

            if (product.getMaxFishWeightGrams() != null) {

                maxTotalWeight = Math.multiplyExact(
                        product.getMaxFishWeightGrams(),
                        item.getQuantity()
                );
            }
        }

        String quantityUnit = sellingType.quantityUnit();
        BigDecimal roundedSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal cuttingSubtotal = roundedSubtotal.subtract(baseSubtotal);

        return new CartItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                sellingType,
                item.getQuantity(),
                quantityUnit,
                basePrice,
                originalBasePrice,
                discountAmount.setScale(2, RoundingMode.HALF_UP),
                cuttingPrice,
                baseSubtotal,
                cuttingSubtotal,
                effectiveUnitPrice,
                cuttingOptionId,
                cuttingName,
                roundedSubtotal,
                product.getMinOrderWeightGrams(),
                product.getWeightIncrementGrams(),
                product.getMinFishWeightGrams(),
                product.getMaxFishWeightGrams(),
                minTotalWeight,
                maxTotalWeight
        );
    }
}
