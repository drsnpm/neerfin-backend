
package com.neerfin.backend.customer.profile.controller;

import com.neerfin.backend.customer.admin.dto.CustomerResponse;
import com.neerfin.backend.customer.profile.dto.CustomerProfileUpdateRequest;
import com.neerfin.backend.customer.profile.service.CustomerProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    public CustomerProfileController(
            CustomerProfileService customerProfileService
    ) {
        this.customerProfileService = customerProfileService;
    }

    // ==========================================
    // GET MY PROFILE
    // ==========================================

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        String mobileNumber = userDetails.getUsername();

        return ResponseEntity.ok(
                customerProfileService.getMyProfile(mobileNumber)
        );
    }

    // ==========================================
    // UPDATE MY PROFILE
    // ==========================================

    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CustomerProfileUpdateRequest request
    ) {

        String mobileNumber = userDetails.getUsername();

        return ResponseEntity.ok(
                customerProfileService.updateMyProfile(
                        mobileNumber,
                        request
                )
        );
    }
}
