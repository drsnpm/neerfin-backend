
package com.neerfin.backend.customer.cart.controller;

import com.neerfin.backend.customer.cart.dto.*;
import com.neerfin.backend.customer.cart.service.CartService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/cart")
@PreAuthorize("hasRole('CUSTOMER')")
@Validated
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ==========================================
    // GET CART
    // ==========================================

    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                cartService.getCart(authentication)
        );
    }

    // ==========================================
    // ADD ITEM TO CART
    // ==========================================

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            Authentication authentication,
            @Valid @RequestBody CartItemAddRequest request
    ) {

        CartResponse response =
                cartService.addItem(authentication, request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    // ==========================================
    // UPDATE CART ITEM
    // ==========================================

    @PatchMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> updateItem(

            Authentication authentication,

            @PathVariable
            @Min(1)
            Long cartItemId,

            @Valid
            @RequestBody
            CartItemUpdateRequest request

    ) {

        return ResponseEntity.ok(
                cartService.updateItem(
                        authentication,
                        cartItemId,
                        request
                )
        );
    }

    // ==========================================
    // REMOVE ITEM FROM CART
    // ==========================================

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> removeItem(

            Authentication authentication,

            @PathVariable
            @Min(1)
            Long cartItemId

    ) {

        return ResponseEntity.ok(
                cartService.removeItem(
                        authentication,
                        cartItemId
                )
        );
    }

    // ==========================================
    // CLEAR CART
    // ==========================================

    @DeleteMapping("/items")
    public ResponseEntity<CartResponse> clearCart(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                cartService.clearCart(authentication)
        );
    }
}
