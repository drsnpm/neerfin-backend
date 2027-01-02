package com.neerfin.backend.order.mapper;

import com.neerfin.backend.order.dto.*;
import com.neerfin.backend.order.entity.Order;
import com.neerfin.backend.order.entity.OrderItem;
import com.neerfin.backend.order.entity.OrderStatusHistory;
import org.springframework.data.domain.Page;
import java.util.List;

public final class OrderMapper {
    private OrderMapper() {}

    public static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderMapper::toItemResponse)
                .toList();
        List<OrderStatusHistoryResponse> history = order.getStatusHistory().stream()
                .map(OrderMapper::toHistoryResponse)
                .toList();

        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getStatus(),
                order.getPaymentMethod(), order.getPaymentStatus(),
                order.getCustomerName(), order.getCustomerMobile(),
                order.getDeliveryAddress(), order.getDeliveryReceiverName(),
                order.getDeliveryReceiverMobile(), order.getCity(), order.getPostalCode(),
                items, history, order.getItemsSubtotal(), order.getDeliveryFee(),
                order.getTotalAmount(), order.getCreatedAt(), order.getUpdatedAt()
        );
    }

    private static OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getProductId(), item.getProductName(),
                item.getProductImageUrl(),
                item.getSellingType(), item.getQuantity(), item.getQuantityUnit(),
                item.getBaseUnitPrice(), item.getCuttingOptionId(), item.getCuttingName(),
                item.getCuttingPrice(), item.getEffectiveUnitPrice(), item.getLineTotal());
    }

    private static OrderStatusHistoryResponse toHistoryResponse(OrderStatusHistory history) {
        return new OrderStatusHistoryResponse(history.getStatus(),
                history.getChangedBy() == null ? null : history.getChangedBy().getName(),
                history.getNote(), history.getCreatedAt());
    }

    public static OrderPageResponse toPage(Page<Order> page) {
        return new OrderPageResponse(page.getContent().stream().map(OrderMapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
