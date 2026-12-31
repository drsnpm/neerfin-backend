
package com.neerfin.backend.customer.admin.dto;

import java.time.LocalDateTime;

public record CustomerCreateResponse(
        boolean success,
        String message,
        CustomerResponse customer,
        LocalDateTime createdAt
) {
}
