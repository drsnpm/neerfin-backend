package com.neerfin.backend.customer.checkout.service;

import java.math.BigDecimal;

public final class DeliveryFeePolicy {

    private static final BigDecimal DELIVERY_FEE =
            new BigDecimal("30.00");

    private static final BigDecimal FREE_DELIVERY_THRESHOLD =
            new BigDecimal("500.00");

    private DeliveryFeePolicy() {
    }

    public static BigDecimal calculate(BigDecimal subtotal) {

        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException(
                    "Subtotal cannot be null or negative."
            );
        }

        if (subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return DELIVERY_FEE;
    }
}