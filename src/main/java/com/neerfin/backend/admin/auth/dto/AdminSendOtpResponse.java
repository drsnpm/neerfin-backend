package com.neerfin.backend.admin.auth.dto;

import java.time.LocalDateTime;

public record AdminSendOtpResponse(
        String message,
        LocalDateTime expiresAt
) {
}