package com.neerfin.backend.customer.wishlist.controller;

import com.neerfin.backend.customer.wishlist.dto.WishlistIdsResponse;
import com.neerfin.backend.customer.wishlist.dto.WishlistItemResponse;
import com.neerfin.backend.customer.wishlist.service.WishlistService;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/wishlist")
@PreAuthorize("hasRole('CUSTOMER')")
@Validated
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>> getWishlist(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                wishlistService.getWishlist(userDetails.getUsername())
        );
    }

    @GetMapping("/ids")
    public ResponseEntity<WishlistIdsResponse> getWishlistIds(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                wishlistService.getWishlistProductIds(userDetails.getUsername())
        );
    }

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistIdsResponse> addToWishlist(
            @PathVariable @Min(1) Long productId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                wishlistService.addProduct(productId, userDetails.getUsername())
        );
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<WishlistIdsResponse> removeFromWishlist(
            @PathVariable @Min(1) Long productId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                wishlistService.removeProduct(productId, userDetails.getUsername())
        );
    }
}
