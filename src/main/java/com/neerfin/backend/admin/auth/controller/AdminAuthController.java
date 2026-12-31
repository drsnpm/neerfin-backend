package com.neerfin.backend.admin.auth.controller;

import com.neerfin.backend.admin.auth.dto.AdminSendOtpRequest;
import com.neerfin.backend.admin.auth.dto.AdminSendOtpResponse;
import com.neerfin.backend.admin.auth.dto.AdminVerifyOtpRequest;
import com.neerfin.backend.admin.auth.dto.AdminVerifyOtpResponse;

import com.neerfin.backend.admin.auth.service.OtpService;
import com.neerfin.backend.admin.auth.service.OtpService.VerificationResult;

import com.neerfin.backend.security.session.service.AuthSessionService;
import com.neerfin.backend.security.session.service.RefreshCookieService;

import com.neerfin.backend.customer.validation.IndianMobileNumber;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth/admin")
public class AdminAuthController {

    private final OtpService otpService;
    private final UserRepository userRepository;
    private final AuthSessionService authSessionService;
    private final RefreshCookieService refreshCookieService;

    public AdminAuthController(
            OtpService otpService,
            UserRepository userRepository,
            AuthSessionService authSessionService,
            RefreshCookieService refreshCookieService
    ) {
        this.otpService = otpService;
        this.userRepository = userRepository;
        this.authSessionService = authSessionService;
        this.refreshCookieService = refreshCookieService;
    }

    // ==========================================
    // MOBILE NUMBER NORMALIZATION
    // ==========================================

    private String normalizeMobile(String mobileNumber) {

        try {

            return IndianMobileNumber.normalize(mobileNumber);

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }

    // ==========================================
    // SEND ADMIN OTP
    // ==========================================

    @PostMapping("/send-otp")
    public ResponseEntity<AdminSendOtpResponse> sendOtp(
            @Valid @RequestBody AdminSendOtpRequest request
    ) {

        // STEP 1: Normalize mobile number.

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        // STEP 2: Find admin.

        User admin = userRepository
                .findByMobileNumber(mobileNumber)
                .orElse(null);

        // STEP 3: Validate admin account.

        if (admin == null
                || admin.getRole() != UserRole.ADMIN
                || !admin.isActive()) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            new AdminSendOtpResponse(
                                    "This mobile number is not registered as an active admin.",
                                    null
                            )
                    );
        }

        // STEP 4: Generate and store OTP.

        try {

            OtpService.GeneratedOtp generatedOtp =
                    otpService.generateAndStoreOtp(mobileNumber);

            return ResponseEntity.ok(
                    new AdminSendOtpResponse(
                            "OTP generated successfully. Check backend console.",
                            generatedOtp.expiresAt()
                    )
            );

        } catch (IllegalStateException exception) {

            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(
                            new AdminSendOtpResponse(
                                    exception.getMessage(),
                                    null
                            )
                    );
        }
    }

    // ==========================================
    // VERIFY ADMIN OTP
    // ==========================================

    @PostMapping("/verify-otp")
    public ResponseEntity<AdminVerifyOtpResponse> verifyOtp(
            @Valid @RequestBody AdminVerifyOtpRequest request,
            HttpServletResponse servletResponse
    ) {

        // STEP 1: Normalize mobile number.

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        // STEP 2: Find admin.

        User admin = userRepository
                .findByMobileNumber(mobileNumber)
                .orElse(null);

        if (admin == null) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            new AdminVerifyOtpResponse(
                                    false,
                                    "Admin account not found.",
                                    null,
                                    null,
                                    0,
                                    null
                            )
                    );
        }

        // STEP 3: Check active status.

        if (!admin.isActive()) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            new AdminVerifyOtpResponse(
                                    false,
                                    "Admin account is inactive.",
                                    null,
                                    null,
                                    0,
                                    null
                            )
                    );
        }

        // STEP 4: Check admin role.

        if (admin.getRole() != UserRole.ADMIN) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            new AdminVerifyOtpResponse(
                                    false,
                                    "Access denied. Admin privileges required.",
                                    null,
                                    null,
                                    0,
                                    null
                            )
                    );
        }

        // STEP 5: Verify OTP.

        VerificationResult verificationResult =
                otpService.verifyOtp(
                        mobileNumber,
                        request.otp()
                );

        // STEP 6: Handle verification result.

        switch (verificationResult) {

            case INVALID_OTP:

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(
                                new AdminVerifyOtpResponse(
                                        false,
                                        "Invalid OTP.",
                                        null,
                                        null,
                                        0,
                                        null
                                )
                        );

            case EXPIRED:

                return ResponseEntity
                        .status(HttpStatus.GONE)
                        .body(
                                new AdminVerifyOtpResponse(
                                        false,
                                        "OTP has expired. Please request a new OTP.",
                                        null,
                                        null,
                                        0,
                                        null
                                )
                        );

            case ALREADY_VERIFIED:

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(
                                new AdminVerifyOtpResponse(
                                        false,
                                        "OTP has already been used.",
                                        null,
                                        null,
                                        0,
                                        null
                                )
                        );

            case MAX_ATTEMPTS_EXCEEDED:

                return ResponseEntity
                        .status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(
                                new AdminVerifyOtpResponse(
                                        false,
                                        "Maximum OTP attempts exceeded. Please request a new OTP.",
                                        null,
                                        null,
                                        0,
                                        null
                                )
                        );

            case SUCCESS:
                break;

            default:

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(
                                new AdminVerifyOtpResponse(
                                        false,
                                        "OTP verification failed.",
                                        null,
                                        null,
                                        0,
                                        null
                                )
                        );
        }

        // STEP 7: Create authentication session.

        AuthSessionService.LoginTokens tokens =
                authSessionService.createSession(admin);

        // STEP 8: Set HTTP-only refresh cookie.

        refreshCookieService.set(
                servletResponse,
                UserRole.ADMIN,
                tokens.refreshToken()
        );

        // STEP 9: Return access token.

        return ResponseEntity.ok(
                new AdminVerifyOtpResponse(
                        true,
                        "Admin login successful.",
                        tokens.access().accessToken(),
                        "Bearer",
                        tokens.access().expiresIn(),
                        tokens.access().role()
                )
        );
    }
}