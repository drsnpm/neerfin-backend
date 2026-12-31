package com.neerfin.backend.inventory.dto;

import com.neerfin.backend.inventory.enums.InventoryTransactionType;

import java.time.LocalDateTime;

public record ProductInventoryTransactionResponse(Long id, Long productId, String productName,
                                                  InventoryTransactionType transactionType, Long quantityDelta,
                                                  String reason, Long createdById,
                                                  String createdByName, String createdByMobileNumber,
                                                  LocalDateTime createdAt) {
}
