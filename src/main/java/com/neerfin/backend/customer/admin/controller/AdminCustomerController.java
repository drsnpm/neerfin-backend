
package com.neerfin.backend.customer.admin.controller;

import com.neerfin.backend.customer.admin.dto.*;
import com.neerfin.backend.customer.admin.service.AdminCustomerService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/admin/customers")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    public AdminCustomerController(
            AdminCustomerService customerService
    ) {
        this.customerService = customerService;
    }

    private static final Set<String> ALLOWED_CUSTOMER_PARAMS = Set.of(
            "name",
            "mobileNumber",
            "active",
            "page",
            "size",
            "sortBy",
            "direction"
    );

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name",
            "mobileNumber",
            "createdAt",
            "updatedAt",
            "id"
    );

    // ==========================================
    // CREATE CUSTOMER
    // ==========================================

    @PostMapping
    public ResponseEntity<CustomerCreateResponse> createCustomer(
            @Valid @RequestBody CustomerCreateRequest request
    ) {

        CustomerCreateResponse response =
                customerService.createCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // GET CUSTOMER BY USER ID
    // ==========================================

    @GetMapping("/{userId}")
    public ResponseEntity<CustomerResponse> getCustomerById(

            @PathVariable
            @Min(1)
            Long userId

    ) {

        return ResponseEntity.ok(
                customerService.getCustomerById(userId)
        );
    }

    // ==========================================
    // GET ALL / SEARCH CUSTOMERS
    // ==========================================

    @GetMapping
    public ResponseEntity<CustomerPageResponse> getAllCustomers(

            @RequestParam Map<String, String> allParams,

            @RequestParam(required = false)
            String name,

            @RequestParam(required = false)
            String mobileNumber,

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,

            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction

    ) {

        // Validate unknown query parameters

        Set<String> unknownParams = new HashSet<>(allParams.keySet());

        unknownParams.removeAll(ALLOWED_CUSTOMER_PARAMS);

        if (!unknownParams.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unsupported query parameter(s): " + unknownParams
            );
        }

        // Validate sorting field

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sortBy value. Allowed values: "
                            + ALLOWED_SORT_FIELDS
            );
        }

        // Validate sorting direction

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new IllegalArgumentException(
                    "Invalid direction. Allowed values: asc, desc"
            );
        }

        return ResponseEntity.ok(
                customerService.getAllCustomers(
                        name,
                        mobileNumber,
                        active,
                        page,
                        size,
                        sortBy,
                        direction.toLowerCase()
                )
        );
    }

    // ==========================================
    // UPDATE CUSTOMER
    // ==========================================

    @PutMapping("/{userId}")
    public ResponseEntity<CustomerResponse> updateCustomer(

            @PathVariable
            @Min(1)
            Long userId,

            @Valid
            @RequestBody
            CustomerUpdateRequest request

    ) {

        return ResponseEntity.ok(
                customerService.updateCustomer(userId, request)
        );
    }

    // ==========================================
    // ACTIVATE / DEACTIVATE CUSTOMER
    // ==========================================

    @PatchMapping("/{userId}/status")
    public ResponseEntity<CustomerResponse> updateCustomerStatus(

            @PathVariable
            @Min(1)
            Long userId,

            @Valid
            @RequestBody
            CustomerStatusUpdateRequest request

    ) {

        return ResponseEntity.ok(
                customerService.updateCustomerStatus(userId, request)
        );
    }
}
