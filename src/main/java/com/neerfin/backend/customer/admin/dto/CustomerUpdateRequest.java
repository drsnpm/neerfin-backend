
package com.neerfin.backend.customer.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerUpdateRequest(

        @NotBlank(message = "Customer name is required.")
        @Size(
                min = 2,
                max = 100,
                message = "Name must contain 2 to 100 characters."
        )
        String name,

        @NotBlank(message = "Mobile number is required.")
        @Pattern(
                regexp = "^(?:\\+91)?[6-9]\\d{9}$",
                message = "Enter a valid Indian mobile number."
        )
        String mobileNumber

) {
}
