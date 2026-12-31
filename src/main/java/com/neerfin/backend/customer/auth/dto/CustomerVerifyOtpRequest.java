
package com.neerfin.backend.customer.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerVerifyOtpRequest(

        @NotBlank(message = "Mobile number is required.")
        @Pattern(
                regexp = "^(?:\\+91)?[6-9]\\d{9}$",
                message = "Enter a valid Indian mobile number."
        )
        String mobileNumber,

        @NotBlank(message = "OTP is required.")
        @Pattern(
                regexp = "^\\d{6}$",
                message = "OTP must contain exactly 6 digits."
        )
        String otp

) {
}
