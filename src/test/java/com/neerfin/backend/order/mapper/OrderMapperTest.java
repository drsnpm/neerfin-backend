package com.neerfin.backend.order.mapper;

import com.neerfin.backend.order.dto.OrderResponse;
import com.neerfin.backend.order.entity.Order;
import com.neerfin.backend.order.entity.OrderItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderMapperTest {

    @Test
    void includesProductImageSnapshotInOrderResponse() {
        Order order = new Order();
        OrderItem item = new OrderItem();
        item.setProductImageUrl("/uploads/product.jpg");
        order.addItem(item);

        OrderResponse response = OrderMapper.toResponse(order);

        assertEquals("/uploads/product.jpg", response.items().get(0).productImageUrl());
    }
}
