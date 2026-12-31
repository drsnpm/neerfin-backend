package com.neerfin.backend.order.dto;

import com.neerfin.backend.order.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(@NotNull OrderStatus status) {}
