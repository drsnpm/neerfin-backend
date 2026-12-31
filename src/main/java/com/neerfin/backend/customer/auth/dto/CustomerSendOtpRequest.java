
package com.neerfin.backend.customer.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerSendOtpRequest(

        @NotBlank(message = "Mobile number is required.")
        @Pattern(
                regexp = "^(?:\\+91)?[6-9]\\d{9}$",
                message = "Enter a valid Indian mobile number."
        )
        String mobileNumber

) {
}
