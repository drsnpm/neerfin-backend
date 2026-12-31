package com.neerfin.backend.admin.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminVerifyOtpRequest(

        @NotBlank(message = "Mobile number is required")
        String mobileNumber,

        @NotBlank(message = "OTP is required")
        @Pattern(
                regexp = "^\\d{6}$",
                message = "OTP must contain exactly 6 digits"
        )
        String otp

) {
}