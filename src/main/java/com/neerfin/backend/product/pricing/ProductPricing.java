package com.neerfin.backend.product.pricing;

import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.enums.SellingType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shared pricing and discount helpers for product catalog and cart calculations.
 */
public final class ProductPricing {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private ProductPricing() {
    }

    /**
     * Validates optional original (MRP / before-discount) price against selling price.
     * Returns an error message when invalid, or {@code null} when valid.
     */
    public static String validateOriginalPrice(
            SellingType sellingType,
            BigDecimal pricePerKg,
            BigDecimal originalPricePerKg,
            BigDecimal pricePerFish,
            BigDecimal originalPricePerFish
    ) {
        if (sellingType == null) {
            return "Selling type is required.";
        }

        if (sellingType.isWeightBased()) {
            if (originalPricePerFish != null) {
                return sellingType + " products must not specify originalPricePerFish.";
            }
            if (originalPricePerKg != null) {
                if (originalPricePerKg.signum() <= 0) {
                    return "Original price per kg must be greater than zero.";
                }
                if (pricePerKg != null && originalPricePerKg.compareTo(pricePerKg) < 0) {
                    return "Original price per kg must be greater than or equal to the selling price.";
                }
            }
        } else {
            if (originalPricePerKg != null) {
                return "WHOLE_FISH products must not specify originalPricePerKg.";
            }
            if (originalPricePerFish != null) {
                if (originalPricePerFish.signum() <= 0) {
                    return "Original price per fish must be greater than zero.";
                }
                if (pricePerFish != null && originalPricePerFish.compareTo(pricePerFish) < 0) {
                    return "Original price per fish must be greater than or equal to the selling price.";
                }
            }
        }

        return null;
    }

    /**
     * Normalizes an optional original price: returns {@code null} when absent or equal to selling price
     * (so only true discounts are persisted and displayed).
     */
    public static BigDecimal normalizeOriginalPrice(BigDecimal sellingPrice, BigDecimal originalPrice) {
        if (originalPrice == null || sellingPrice == null) {
            return null;
        }
        if (originalPrice.compareTo(sellingPrice) <= 0) {
            return null;
        }
        return originalPrice.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates the integer discount percentage (0–99) when {@code originalPrice > sellingPrice}.
     * Returns {@code 0} when there is no active discount.
     */
    public static int calculateDiscountPercentage(BigDecimal sellingPrice, BigDecimal originalPrice) {
        if (sellingPrice == null || originalPrice == null) {
            return 0;
        }
        if (originalPrice.signum() <= 0 || originalPrice.compareTo(sellingPrice) <= 0) {
            return 0;
        }
        BigDecimal savings = originalPrice.subtract(sellingPrice);
        return savings
                .multiply(HUNDRED)
                .divide(originalPrice, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    public static int calculateDiscountPercentage(Product product) {
        if (product == null || product.getSellingType() == null) {
            return 0;
        }
        if (product.getSellingType().isWeightBased()) {
            return calculateDiscountPercentage(product.getPricePerKg(), product.getOriginalPricePerKg());
        }
        return calculateDiscountPercentage(product.getPricePerFish(), product.getOriginalPricePerFish());
    }

    public static BigDecimal resolveSellingUnitPrice(Product product) {
        return product.getSellingType().isWeightBased()
                ? product.getPricePerKg()
                : product.getPricePerFish();
    }

    public static BigDecimal resolveOriginalUnitPrice(Product product) {
        BigDecimal selling = resolveSellingUnitPrice(product);
        BigDecimal original = product.getSellingType().isWeightBased()
                ? product.getOriginalPricePerKg()
                : product.getOriginalPricePerFish();
        return normalizeOriginalPrice(selling, original);
    }
}
