
package com.neerfin.backend.customer.auth.dto;

import java.time.LocalDateTime;

public record CustomerSendOtpResponse(

        boolean success,
        String message,
        LocalDateTime expiresAt,
        String developmentOtp

) {
}
