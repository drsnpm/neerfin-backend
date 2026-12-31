package com.neerfin.backend.order.dto;
import com.neerfin.backend.order.enums.OrderStatus;
import java.time.LocalDateTime;
public record OrderStatusHistoryResponse(OrderStatus status,String changedByName,String note,LocalDateTime createdAt) {}
