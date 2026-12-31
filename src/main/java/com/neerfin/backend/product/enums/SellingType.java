package com.neerfin.backend.product.enums;

public enum SellingType {
    /** Whole fish sold by weight before processing (per kg). */
    WEIGHT,
    /** Processed fish sold by net weight after processing (per kg). */
    PROCESSED_WEIGHT,
    /** Whole fish sold per individual fish count. */
    WHOLE_FISH;

    public boolean isWeightBased() {
        return this == WEIGHT || this == PROCESSED_WEIGHT;
    }

    public boolean requiresCuttingOption() {
        return this != PROCESSED_WEIGHT;
    }

    public String quantityUnit() {
        return isWeightBased() ? "GRAM" : "FISH";
    }
}
