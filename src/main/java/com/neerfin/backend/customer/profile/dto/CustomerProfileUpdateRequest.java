
package com.neerfin.backend.customer.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerProfileUpdateRequest(

        @NotBlank(message = "Customer name is required")
        @Size(max = 100)
        String name

) {
}
