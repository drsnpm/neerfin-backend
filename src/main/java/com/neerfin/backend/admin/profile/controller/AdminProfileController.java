package com.neerfin.backend.admin.profile.controller;

import com.neerfin.backend.admin.profile.dto.AdminProfileResponse;
import com.neerfin.backend.admin.profile.service.AdminProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProfileController {

    private final AdminProfileService adminProfileService;

    public AdminProfileController(
            AdminProfileService adminProfileService
    ) {
        this.adminProfileService = adminProfileService;
    }

    // ==========================================
    // GET LOGGED-IN ADMIN PROFILE
    // ==========================================

    @GetMapping("/me")
    public ResponseEntity<AdminProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        String mobileNumber = userDetails.getUsername();

        return ResponseEntity.ok(
                adminProfileService.getMyProfile(mobileNumber)
        );
    }
}