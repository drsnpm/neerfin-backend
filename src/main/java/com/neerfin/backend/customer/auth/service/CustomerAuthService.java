
package com.neerfin.backend.customer.auth.service;

import com.neerfin.backend.admin.auth.service.OtpService;
import com.neerfin.backend.security.session.service.AuthSessionService;
import com.neerfin.backend.customer.admin.dto.CustomerResponse;
import com.neerfin.backend.customer.auth.dto.*;
import com.neerfin.backend.customer.mapper.CustomerMapper;
import com.neerfin.backend.customer.validation.IndianMobileNumber;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerAuthService {

    private final OtpService otpService;
    private final UserRepository userRepository;
    private final AuthSessionService authSessionService;

    @Value("${app.auth.expose-otp:false}")
    private boolean exposeOtp;

    public CustomerAuthService(
            OtpService otpService,
            UserRepository userRepository,
            AuthSessionService authSessionService
    ) {
        this.otpService = otpService;
        this.userRepository = userRepository;
        this.authSessionService = authSessionService;
    }

    // ==========================================
    // SEND CUSTOMER OTP
    // ==========================================

    @Transactional
    public CustomerSendOtpResponse sendOtp(
            CustomerSendOtpRequest request
    ) {

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        User existingUser = userRepository
                .findByMobileNumber(mobileNumber)
                .orElse(null);

        // Prevent Admin and Employee from customer login.

        if (existingUser != null
                && existingUser.getRole() != UserRole.CUSTOMER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This mobile number cannot be used for customer login."
            );
        }

        // Prevent inactive customers from logging in.

        if (existingUser != null && !existingUser.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your customer account is inactive."
            );
        }

        try {

            OtpService.GeneratedOtp generatedOtp =
                    otpService.generateAndStoreOtp(mobileNumber);

            String developmentOtp =
                    exposeOtp ? generatedOtp.code() : null;

            return new CustomerSendOtpResponse(
                    true,
                    "OTP generated successfully.",
                    generatedOtp.expiresAt(),
                    developmentOtp
            );

        } catch (IllegalStateException exception) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    exception.getMessage()
            );
        }
    }

    // ==========================================
    // VERIFY OTP AND LOGIN
    // ==========================================

    @Transactional
    public CustomerLoginResult verifyOtp(
            CustomerVerifyOtpRequest request
    ) {

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        // STEP 1: Find existing customer.

        User customer = userRepository
                .findByMobileNumber(mobileNumber)
                .orElse(null);

        // STEP 2: Prevent Admin and Employee login.

        if (customer != null
                && customer.getRole() != UserRole.CUSTOMER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This mobile number cannot be used for customer login."
            );
        }

        // STEP 3: Check active status.

        if (customer != null && !customer.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your customer account is inactive."
            );
        }

        // STEP 4: Verify OTP.

        String verificationResult = String.valueOf(
                otpService.verifyOtp(
                        mobileNumber,
                        request.otp()
                )
        );

        if (!"SUCCESS".equalsIgnoreCase(verificationResult)) {

            HttpStatus status = switch (
                    verificationResult.toUpperCase()
                    ) {

                case "MAX_ATTEMPTS_EXCEEDED" ->
                        HttpStatus.TOO_MANY_REQUESTS;

                case "EXPIRED" ->
                        HttpStatus.GONE;

                default ->
                        HttpStatus.UNAUTHORIZED;
            };

            throw new ResponseStatusException(
                    status,
                    "OTP verification failed: " + verificationResult
            );
        }

        // STEP 5: Create customer only after OTP success.

        if (customer == null) {

            customer = new User();

            customer.setName("Superstar");
            customer.setMobileNumber(mobileNumber);
            customer.setRole(UserRole.CUSTOMER);
            customer.setActive(true);

            customer = userRepository.save(customer);
        }

        // STEP 6: Create shared authentication session.

        AuthSessionService.LoginTokens tokens =
                authSessionService.createSession(customer);

        // STEP 7: Prepare customer profile response.

        CustomerResponse customerResponse =
                CustomerMapper.toResponse(customer);

        // STEP 8: Return access token and customer details.

        CustomerAuthResponse response =
                new CustomerAuthResponse(
                        true,
                        "Customer login successful.",
                        tokens.access().accessToken(),
                        tokens.access().tokenType(),
                        tokens.access().expiresIn(),
                        customerResponse
                );

        return new CustomerLoginResult(
                response,
                tokens.refreshToken()
        );
    }

    // ==========================================
    // COMMON MOBILE NORMALIZATION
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
    // CUSTOMER LOGIN RESULT
    // ==========================================

    public record CustomerLoginResult(
            CustomerAuthResponse response,
            String refreshToken
    ) {}
}
