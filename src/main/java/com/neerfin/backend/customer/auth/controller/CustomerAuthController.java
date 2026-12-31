
package com.neerfin.backend.customer.auth.controller;

import com.neerfin.backend.customer.auth.dto.*;
import com.neerfin.backend.customer.auth.service.CustomerAuthService;
import com.neerfin.backend.customer.auth.service.CustomerAuthService.CustomerLoginResult;

import com.neerfin.backend.security.session.service.RefreshCookieService;
import com.neerfin.backend.user.entity.UserRole;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/customer")
public class CustomerAuthController {

    private final CustomerAuthService customerAuthService;
    private final RefreshCookieService refreshCookieService;

    public CustomerAuthController(
            CustomerAuthService customerAuthService,
            RefreshCookieService refreshCookieService
    ) {
        this.customerAuthService = customerAuthService;
        this.refreshCookieService = refreshCookieService;
    }

    // ==========================================
    // SEND CUSTOMER OTP
    // ==========================================

    @PostMapping("/send-otp")
    public ResponseEntity<CustomerSendOtpResponse> sendOtp(
            @Valid @RequestBody CustomerSendOtpRequest request
    ) {

        return ResponseEntity.ok(
                customerAuthService.sendOtp(request)
        );
    }

    // ==========================================
    // VERIFY OTP AND LOGIN
    // ==========================================

    @PostMapping("/verify-otp")
    public ResponseEntity<CustomerAuthResponse> verifyOtp(
            @Valid @RequestBody CustomerVerifyOtpRequest request,
            HttpServletResponse servletResponse
    ) {

        // Verify OTP and create customer session.

        CustomerLoginResult result =
                customerAuthService.verifyOtp(request);

        // Set refresh token in HTTP-only cookie.

        refreshCookieService.set(
                servletResponse,
                UserRole.CUSTOMER,
                result.refreshToken()
        );

        // Return customer authentication response.

        return ResponseEntity.ok(
                result.response()
        );
    }
}
