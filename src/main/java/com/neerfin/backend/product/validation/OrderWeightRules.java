package com.neerfin.backend.product.validation;

import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.enums.SellingType;

/**
 * Shared validation rules for weight-based products (WEIGHT and PROCESSED_WEIGHT).
 * All weights and quantities are stored and evaluated in grams.
 */
public final class OrderWeightRules {

    private OrderWeightRules() {
    }

    public static String validateProductConfig(
            SellingType sellingType,
            Long minOrderWeightGrams,
            Long weightIncrementGrams
    ) {
        if (sellingType == null) {
            return "Selling type is required.";
        }

        if (sellingType.isWeightBased()) {
            if (minOrderWeightGrams == null || minOrderWeightGrams <= 0) {
                return sellingType + " products require a positive minimum order weight in grams.";
            }
            if (weightIncrementGrams == null || weightIncrementGrams <= 0) {
                return sellingType + " products require a positive weight increment in grams.";
            }
            return null;
        }

        if (minOrderWeightGrams != null || weightIncrementGrams != null) {
            return "WHOLE_FISH products must not have minimum order weight or weight increment.";
        }

        return null;
    }

    /**
     * Validates a total weight quantity for a weight-based product.
     * Returns an error message when invalid, or {@code null} when valid.
     */
    public static String validateCartQuantity(Product product, long quantityGrams) {
        if (!product.getSellingType().isWeightBased()) {
            return quantityGrams > 0 ? null : "Quantity must be greater than zero.";
        }

        Long minWeight = product.getMinOrderWeightGrams();
        Long increment = product.getWeightIncrementGrams();

        if (minWeight == null || minWeight <= 0 || increment == null || increment <= 0) {
            return "Weight configuration is missing for " + product.getName() + ".";
        }

        if (quantityGrams < minWeight) {
            return "Minimum order weight for " + product.getName()
                    + " is " + minWeight + " grams.";
        }

        if ((quantityGrams - minWeight) % increment != 0) {
            return "Weight for " + product.getName()
                    + " must start at " + minWeight + " grams and increase in steps of "
                    + increment + " grams.";
        }

        return null;
    }

    /**
     * Validates an incremental quantity added to an existing weight-based cart item.
     */
    public static String validateAdditionalQuantity(Product product, long addedGrams) {
        if (!product.getSellingType().isWeightBased()) {
            return addedGrams > 0 ? null : "Quantity must be greater than zero.";
        }

        Long increment = product.getWeightIncrementGrams();
        if (increment == null || increment <= 0) {
            return "Weight configuration is missing for " + product.getName() + ".";
        }

        if (addedGrams <= 0 || addedGrams % increment != 0) {
            return "Additional weight for " + product.getName()
                    + " must be a positive multiple of " + increment + " grams.";
        }

        return null;
    }
}
