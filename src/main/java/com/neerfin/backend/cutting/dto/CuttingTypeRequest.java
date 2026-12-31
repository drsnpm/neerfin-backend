
package com.neerfin.backend.cutting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CuttingTypeRequest(

        @NotBlank(message = "Cutting type name is required")
        @Size(min = 2, max = 100, message = "Cutting type name must be between 2 and 100 characters")
        String name,

        Boolean isActive

) {
}
