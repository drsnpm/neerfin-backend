
package com.neerfin.backend.product.dto;

import jakarta.validation.constraints.NotNull;

public record ProductAvailabilityUpdateRequest(

        @NotNull
        Boolean isAvailable

) {
}
