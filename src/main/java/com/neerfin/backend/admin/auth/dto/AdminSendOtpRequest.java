package com.neerfin.backend.admin.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminSendOtpRequest(

        @NotBlank(message = "Mobile number is required")
        String mobileNumber

) {
}