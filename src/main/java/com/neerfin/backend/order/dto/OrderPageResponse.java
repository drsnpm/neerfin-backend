package com.neerfin.backend.order.dto;

import java.util.List;

public record OrderPageResponse(
        List<OrderResponse> content, int page, int size,
        long totalElements, int totalPages, boolean last
) {}
