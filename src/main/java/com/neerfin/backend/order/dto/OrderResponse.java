package com.neerfin.backend.order.dto;

import com.neerfin.backend.order.enums.OrderStatus;
import com.neerfin.backend.order.enums.PaymentMethod;
import com.neerfin.backend.order.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        String customerName,
        String customerMobile,
        String deliveryAddress,
        String deliveryReceiverName,
        String deliveryReceiverMobile,
        String city,
        String postalCode,
        List<OrderItemResponse> items,
        List<OrderStatusHistoryResponse> statusHistory,
        BigDecimal itemsSubtotal,
        BigDecimal deliveryFee,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
