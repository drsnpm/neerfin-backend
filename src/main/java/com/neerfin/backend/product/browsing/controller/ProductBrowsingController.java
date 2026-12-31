
package com.neerfin.backend.product.browsing.controller;

import com.neerfin.backend.product.browsing.dto.ProductBrowsePageResponse;
import com.neerfin.backend.product.browsing.dto.ProductBrowseResponse;
import com.neerfin.backend.product.browsing.service.ProductBrowsingService;
import com.neerfin.backend.product.enums.SellingType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductBrowsingController {

    private final ProductBrowsingService productBrowsingService;

    public ProductBrowsingController(
            ProductBrowsingService productBrowsingService
    ) {
        this.productBrowsingService = productBrowsingService;
    }

    // --------------------------------------------------
    // BROWSE PRODUCTS
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<ProductBrowsePageResponse> getProducts(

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
            Long categoryId,

            @RequestParam(required = false)
            SellingType sellingType,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "DESC")
            String direction

    ) {
        return ResponseEntity.ok(
                productBrowsingService.getProducts(
                        page,
                        size,
                        search,
                        categoryId,
                        sellingType,
                        sortBy,
                        direction
                )
        );
    }

    // --------------------------------------------------
    // GET PRODUCT DETAILS
    // --------------------------------------------------

    @GetMapping("/{productId}")
    public ResponseEntity<ProductBrowseResponse> getProductById(

            @PathVariable
            @Min(1)
            Long productId

    ) {
        return ResponseEntity.ok(
                productBrowsingService.getProductById(productId)
        );
    }
}
