
package com.neerfin.backend.customer.admin.dto;

import java.time.LocalDateTime;

public record CustomerResponse(

        Long userId,
        String name,
        String mobileNumber,
        String role,
        boolean active,
        LocalDateTime createdAt

) {
}
