package com.neerfin.backend.customer.checkout.dto;

import com.neerfin.backend.customer.cart.dto.CartItemResponse;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutSummaryResponse(

        Long addressId,

        String fullAddress,
        String city,
        String postalCode,

        String receiverName,
        String receiverMobile,

        BigDecimal latitude,
        BigDecimal longitude,

        List<CartItemResponse> items,

        BigDecimal itemsSubtotal,
        BigDecimal deliveryFee,
        BigDecimal totalAmount

) {
}