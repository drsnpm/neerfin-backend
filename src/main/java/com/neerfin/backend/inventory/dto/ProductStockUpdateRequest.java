package com.neerfin.backend.inventory.dto;

import com.neerfin.backend.inventory.enums.InventoryTransactionType;
import jakarta.validation.constraints.*;

public record ProductStockUpdateRequest(@NotNull InventoryTransactionType transactionType, @NotNull Long quantity,
                                        @NotBlank @Size(max = 255) String reason) {
}
