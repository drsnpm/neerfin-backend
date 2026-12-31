
package com.neerfin.backend.customer.admin.dto;

import jakarta.validation.constraints.NotNull;

public record CustomerStatusUpdateRequest(

        @NotNull(message = "Active status is required")
        Boolean active

) {
}
