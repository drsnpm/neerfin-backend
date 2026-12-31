
package com.neerfin.backend.product.controller;

import com.neerfin.backend.product.dto.*;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.product.service.ProductService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    private static final Set<String> ALLOWED_PRODUCT_PARAMS = Set.of(
            "page",
            "size",
            "search",
            "categoryId",
            "sellingType",
            "available",
            "active"
    );

    // --------------------------------------------------
    // CREATE PRODUCT
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request
    ) {

        ProductResponse response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // --------------------------------------------------
    // GET ALL PRODUCTS
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<ProductPageResponse> getAllProducts(

            @RequestParam Map<String, String> allParams,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,

            @RequestParam(defaultValue = "12")
            @Min(1)
            @Max(100)
            int size,

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            @Min(1)
            Long categoryId,

            @RequestParam(required = false)
            SellingType sellingType,

            @RequestParam(required = false)
            Boolean available,

            @RequestParam(required = false)
            Boolean active

    ) {

        // Validate unknown query parameters
        Set<String> unknownParams = new HashSet<>(allParams.keySet());

        unknownParams.removeAll(ALLOWED_PRODUCT_PARAMS);

        if (!unknownParams.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unsupported query parameter(s): " + unknownParams
            );
        }

        // Fetch filtered and paginated products
        ProductPageResponse response =
                productService.getAllProducts(
                        page,
                        size,
                        search,
                        categoryId,
                        sellingType,
                        available,
                        active
                );

        return ResponseEntity.ok(response);
    }

    // --------------------------------------------------
    // GET PRODUCT BY ID
    // --------------------------------------------------

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(

            @PathVariable
            @Min(1)
            Long productId

    ) {

        return ResponseEntity.ok(
                productService.getProductById(productId)
        );
    }

    // --------------------------------------------------
    // UPDATE PRODUCT
    // --------------------------------------------------

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(

            @PathVariable
            @Min(1)
            Long productId,

            @Valid
            @RequestBody
            ProductUpdateRequest request

    ) {

        return ResponseEntity.ok(
                productService.updateProduct(productId, request)
        );
    }

    // --------------------------------------------------
    // UPDATE ACTIVE STATUS
    // --------------------------------------------------

    @PatchMapping("/{productId}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(

            @PathVariable
            @Min(1)
            Long productId,

            @Valid
            @RequestBody
            ProductStatusUpdateRequest request

    ) {

        return ResponseEntity.ok(
                productService.updateProductStatus(productId, request)
        );
    }

    // --------------------------------------------------
    // UPDATE AVAILABILITY
    // --------------------------------------------------

    @PatchMapping("/{productId}/availability")
    public ResponseEntity<ProductResponse> updateProductAvailability(

            @PathVariable
            @Min(1)
            Long productId,

            @Valid
            @RequestBody
            ProductAvailabilityUpdateRequest request

    ) {

        return ResponseEntity.ok(
                productService.updateProductAvailability(
                        productId,
                        request
                )
        );
    }

    // --------------------------------------------------
    // SOFT DELETE PRODUCT
    // --------------------------------------------------

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(

            @PathVariable
            @Min(1)
            Long productId

    ) {

        productService.deleteProduct(productId);

        return ResponseEntity.noContent().build();
    }
}
