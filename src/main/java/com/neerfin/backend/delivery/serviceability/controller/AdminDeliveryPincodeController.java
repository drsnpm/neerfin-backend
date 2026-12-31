
package com.neerfin.backend.delivery.serviceability.controller;

import com.neerfin.backend.delivery.serviceability.dto.*;
import com.neerfin.backend.delivery.serviceability.service.DeliveryServiceabilityService;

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
@RequestMapping("/api/admin/delivery/pincodes")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminDeliveryPincodeController {

    private final DeliveryServiceabilityService service;

    public AdminDeliveryPincodeController(
            DeliveryServiceabilityService service
    ) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PincodeResponse> create(
            @Valid @RequestBody PincodeCreateRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<PincodePageResponse> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean activeOnly,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam Map<String, String> allParams
    ) {
        Set<String> allowedParams = Set.of(
                "search",
                "activeOnly",
                "page",
                "size"
        );

        Set<String> unknownParams = new HashSet<>(allParams.keySet());
        unknownParams.removeAll(allowedParams);

        if (!unknownParams.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unknown query parameter(s): " + unknownParams
            );
        }

        return ResponseEntity.ok(
                service.getAll(search, activeOnly, page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PincodeResponse> getById(
            @PathVariable @Min(1) Long id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PincodeResponse> update(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody PincodeUpdateRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PincodeResponse> updateStatus(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody PincodeStatusRequest request
    ) {
        return ResponseEntity.ok(service.updateStatus(id, request));
    }
}
