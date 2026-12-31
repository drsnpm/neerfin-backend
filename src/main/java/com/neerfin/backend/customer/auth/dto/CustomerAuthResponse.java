
package com.neerfin.backend.customer.auth.dto;

import com.neerfin.backend.customer.admin.dto.CustomerResponse;

public record CustomerAuthResponse(

        boolean success,
        String message,
        String accessToken,
        String tokenType,
        long expiresIn,
        CustomerResponse customer

) {
}
