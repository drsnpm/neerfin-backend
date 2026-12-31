package com.neerfin.backend.delivery.serviceability.controller;

import com.neerfin.backend.delivery.serviceability.dto.DeliveryCheckResponse;
import com.neerfin.backend.delivery.serviceability.service.DeliveryServiceabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/delivery")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerDeliveryCheckController {

    private final DeliveryServiceabilityService service;

    public CustomerDeliveryCheckController(DeliveryServiceabilityService service) {
        this.service = service;
    }

    @GetMapping("/check")
    public ResponseEntity<DeliveryCheckResponse> check(
            @RequestParam String postalCode) {
        return ResponseEntity.ok(service.checkDelivery(postalCode));
    }
}
