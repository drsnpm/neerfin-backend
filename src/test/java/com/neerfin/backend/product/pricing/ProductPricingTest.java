package com.neerfin.backend.product.pricing;

import com.neerfin.backend.product.enums.SellingType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductPricingTest {

    @Test
    void calculatesDiscountPercentageWhenOriginalPriceIsHigher() {
        assertEquals(20, ProductPricing.calculateDiscountPercentage(
                new BigDecimal("400.00"),
                new BigDecimal("500.00")
        ));
        assertEquals(17, ProductPricing.calculateDiscountPercentage(
                new BigDecimal("499.00"),
                new BigDecimal("599.00")
        ));
    }

    @Test
    void returnsZeroDiscountWhenNoOriginalPriceOrEqual() {
        assertEquals(0, ProductPricing.calculateDiscountPercentage(
                new BigDecimal("400.00"),
                null
        ));
        assertEquals(0, ProductPricing.calculateDiscountPercentage(
                new BigDecimal("400.00"),
                new BigDecimal("400.00")
        ));
    }

    @Test
    void normalizesEqualOriginalPriceToNull() {
        assertNull(ProductPricing.normalizeOriginalPrice(
                new BigDecimal("500.00"),
                new BigDecimal("500.00")
        ));
        assertEquals(new BigDecimal("600.00"), ProductPricing.normalizeOriginalPrice(
                new BigDecimal("500.00"),
                new BigDecimal("600")
        ));
    }

    @Test
    void rejectsOriginalPriceLowerThanSellingPrice() {
        assertNotNull(ProductPricing.validateOriginalPrice(
                SellingType.WEIGHT,
                new BigDecimal("500.00"),
                new BigDecimal("450.00"),
                null,
                null
        ));
        assertNull(ProductPricing.validateOriginalPrice(
                SellingType.WEIGHT,
                new BigDecimal("500.00"),
                new BigDecimal("600.00"),
                null,
                null
        ));
        assertNotNull(ProductPricing.validateOriginalPrice(
                SellingType.WHOLE_FISH,
                null,
                new BigDecimal("600.00"),
                new BigDecimal("500.00"),
                null
        ));
    }
}
