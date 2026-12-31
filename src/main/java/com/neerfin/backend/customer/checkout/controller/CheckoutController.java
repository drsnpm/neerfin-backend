package com.neerfin.backend.customer.checkout.controller;

import com.neerfin.backend.customer.checkout.dto.CheckoutRequest;
import com.neerfin.backend.customer.checkout.dto.CheckoutSummaryResponse;
import com.neerfin.backend.customer.checkout.service.CheckoutService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/checkout")
@PreAuthorize("hasRole('CUSTOMER')")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/summary")
    public ResponseEntity<CheckoutSummaryResponse> getCheckoutSummary(
            @Valid @RequestBody CheckoutRequest request,
            Authentication authentication
    ) {

        CheckoutSummaryResponse response =
                checkoutService.getCheckoutSummary(
                        request.addressId(),
                        authentication
                );

        return ResponseEntity.ok(response);
    }
}