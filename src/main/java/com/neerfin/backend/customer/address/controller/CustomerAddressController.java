package com.neerfin.backend.customer.address.controller;

import com.neerfin.backend.customer.address.dto.CustomerAddressRequest;
import com.neerfin.backend.customer.address.dto.CustomerAddressResponse;
import com.neerfin.backend.customer.address.service.CustomerAddressService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/addresses")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerAddressController {

    private final CustomerAddressService addressService;

    public CustomerAddressController(
            CustomerAddressService addressService
    ) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<CustomerAddressResponse> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CustomerAddressRequest request
    ) {
        CustomerAddressResponse response =
                addressService.addAddress(
                        userDetails.getUsername(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerAddressResponse>> getMyAddresses(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                addressService.getMyAddresses(userDetails.getUsername())
        );
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<CustomerAddressResponse> getMyAddressById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
                addressService.getMyAddressById(
                        userDetails.getUsername(),
                        addressId
                )
        );
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<CustomerAddressResponse> updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId,
            @Valid @RequestBody CustomerAddressRequest request
    ) {
        return ResponseEntity.ok(
                addressService.updateAddress(
                        userDetails.getUsername(),
                        addressId,
                        request
                )
        );
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId
    ) {
        addressService.deleteAddress(
                userDetails.getUsername(),
                addressId
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<CustomerAddressResponse> setDefaultAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
                addressService.setDefaultAddress(
                        userDetails.getUsername(),
                        addressId
                )
        );
    }
}