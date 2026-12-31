package com.neerfin.backend.customer.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(

        Long cartId,

        Long customerId,

        Integer itemCount,

        BigDecimal subtotal,

        List<CartItemResponse> items,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}