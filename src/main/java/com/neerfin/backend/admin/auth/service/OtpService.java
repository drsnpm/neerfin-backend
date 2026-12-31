
package com.neerfin.backend.admin.auth.service;

import org.springframework.transaction.annotation.Propagation;
import com.neerfin.backend.admin.auth.entity.OtpVerification;
import com.neerfin.backend.admin.auth.repository.OtpVerificationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
public class OtpService {

    private static final Logger log =
            LoggerFactory.getLogger(OtpService.class);

    private final OtpVerificationRepository otpRepository;
    private final boolean logOtp;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int HASH_ITERATIONS = 210_000;
    private static final int HASH_BITS = 256;
    private static final int MAX_OTP_ATTEMPTS = 5;

    public OtpService(
            OtpVerificationRepository otpRepository,
            @Value("${app.auth.log-otp:false}") boolean logOtp
    ) {
        this.otpRepository = otpRepository;
        this.logOtp = logOtp;
    }

    // Generate and store OTP

    @Transactional
    public GeneratedOtp generateAndStoreOtp(String mobileNumber) {

        OtpVerification verification = otpRepository
                .findByMobileNumber(mobileNumber)
                .orElseGet(OtpVerification::new);

        LocalDateTime now = LocalDateTime.now();

        // 60-second cooldown

        if (verification.getId() != null
                && verification.getCreatedAt()
                .plusSeconds(60)
                .isAfter(now)) {

            throw new IllegalStateException(
                    "Please wait 60 seconds before requesting another OTP."
            );
        }

        // Generate six-digit OTP

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        // Generate random salt

        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);

        // Hash OTP

        String otpHash = hashOtp(otp, salt);

        // Save OTP information

        verification.setMobileNumber(mobileNumber);
        verification.setOtpHash(otpHash);
        verification.setOtpSalt(
                HexFormat.of().formatHex(salt)
        );
        verification.setExpiresAt(
                now.plusMinutes(OTP_EXPIRY_MINUTES)
        );
        verification.setAttempts(0);
        verification.setVerifiedAt(null);
        verification.setCreatedAt(now);

        otpRepository.save(verification);

        // Display OTP in backend console only in development

        if (logOtp) {
            log.info(
                    "\n========== ADMIN LOGIN OTP ==========\n" +
                            "Mobile Number : {}\n" +
                            "OTP           : {}\n" +
                            "Expires At    : {}\n" +
                            "=====================================",
                    maskMobileNumber(mobileNumber),
                    otp,
                    verification.getExpiresAt()
            );
        }

        return new GeneratedOtp(
                otp,
                verification.getExpiresAt()
        );
    }

    // Verify OTP

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public VerificationResult verifyOtp(
            String mobileNumber,
            String submittedOtp
    ) {

        OtpVerification verification = otpRepository
                .findByMobileNumberForUpdate(mobileNumber)
                .orElse(null);

        if (verification == null) {
            return VerificationResult.INVALID_OTP;
        }

        LocalDateTime now = LocalDateTime.now();

        if (verification.getVerifiedAt() != null) {
            return VerificationResult.ALREADY_VERIFIED;
        }

        if (verification.getAttempts() >= MAX_OTP_ATTEMPTS) {
            return VerificationResult.MAX_ATTEMPTS_EXCEEDED;
        }

        if (!verification.getExpiresAt().isAfter(now)) {
            return VerificationResult.EXPIRED;
        }

        byte[] salt = HexFormat.of().parseHex(
                verification.getOtpSalt()
        );

        String submittedHash = hashOtp(
                submittedOtp,
                salt
        );

        boolean matches = MessageDigest.isEqual(
                HexFormat.of().parseHex(
                        verification.getOtpHash()
                ),
                HexFormat.of().parseHex(
                        submittedHash
                )
        );

        if (!matches) {

            verification.setAttempts(
                    verification.getAttempts() + 1
            );

            if (verification.getAttempts() >= MAX_OTP_ATTEMPTS) {
                return VerificationResult.MAX_ATTEMPTS_EXCEEDED;
            }

            return VerificationResult.INVALID_OTP;
        }

        verification.setVerifiedAt(now);

        return VerificationResult.SUCCESS;
    }

    // PBKDF2 hashing

    private String hashOtp(String otp, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                otp.toCharArray(),
                salt,
                HASH_ITERATIONS,
                HASH_BITS
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory
                    .generateSecret(spec)
                    .getEncoded();

            return HexFormat.of().formatHex(hash);

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Unable to securely hash OTP",
                    exception
            );

        } finally {
            spec.clearPassword();
        }
    }

    // Mask mobile number in logs

    private String maskMobileNumber(String mobileNumber) {

        if (mobileNumber == null || mobileNumber.length() <= 4) {
            return "****";
        }

        return "*".repeat(mobileNumber.length() - 4)
                + mobileNumber.substring(mobileNumber.length() - 4);
    }

    // Result types

    public enum VerificationResult {
        SUCCESS,
        INVALID_OTP,
        EXPIRED,
        ALREADY_VERIFIED,
        MAX_ATTEMPTS_EXCEEDED
    }

    public record GeneratedOtp(
            String code,
            LocalDateTime expiresAt
    ) {
    }
}
