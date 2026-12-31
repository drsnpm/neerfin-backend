package com.neerfin.backend.admin.profile.dto;

import java.time.LocalDateTime;

public record AdminProfileResponse(

        Long userId,
        String name,
        String mobileNumber,
        String role,
        boolean active,
        LocalDateTime createdAt

) {
}