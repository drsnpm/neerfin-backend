
package com.neerfin.backend.inventory.controller;

import com.neerfin.backend.inventory.dto.*;
import com.neerfin.backend.inventory.service.InventoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

// All endpoints in this controller are for admin product inventory.
@RequestMapping("/api/admin/products")

// Enables validation of path variables and request parameters.
@Validated

public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    // --------------------------------------------------
    // UPDATE PRODUCT STOCK
    // --------------------------------------------------

    // POST creates a new inventory transaction.
    // Example: Add 10 kg of stock to product ID 1.
    @PostMapping("/{productId}/inventory")

    // Successful stock transaction creation returns HTTP 201.
    @ResponseStatus(HttpStatus.CREATED)

    // Only authenticated ADMIN users can update stock.
    @PreAuthorize("hasRole('ADMIN')")

    public ProductInventoryTransactionResponse update(
            // Product ID must be a positive number.
            @PathVariable
            @Min(1) Long productId,

            // Validate incoming stock transaction request.
            @Valid
            @RequestBody ProductStockUpdateRequest request
    ) {
        return service.updateStock(productId, request);
    }


    // --------------------------------------------------
    // GET PRODUCT INVENTORY HISTORY
    // --------------------------------------------------

    // Returns stock transaction history for a product.
    @GetMapping("/{productId}/inventory")

    // Only ADMIN users can view inventory history.
    @PreAuthorize("hasRole('ADMIN')")

    public List<ProductInventoryTransactionResponse> history(
            // Product ID must be positive.
            @PathVariable
            @Min(1) Long productId
    ) {
        return service.history(productId);
    }
}
