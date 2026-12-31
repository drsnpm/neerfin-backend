
package com.neerfin.backend.security.session.service;

import com.neerfin.backend.security.session.dto.TokenResponse;
import com.neerfin.backend.security.session.entity.RefreshToken;
import com.neerfin.backend.security.session.repository.RefreshTokenRepository;
import com.neerfin.backend.security.jwt.JwtService;
import com.neerfin.backend.user.entity.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthSessionService {

    private static final int REFRESH_TOKEN_BYTES = 64;

    private final RefreshTokenRepository repository;
    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long refreshExpirationDays;

    public AuthSessionService(
            RefreshTokenRepository repository,
            JwtService jwtService,
            @Value("${app.jwt.refresh-expiration-days:30}")
            long refreshExpirationDays
    ) {
        this.repository = repository;
        this.jwtService = jwtService;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    // ==========================================
    // CREATE SESSION
    // ==========================================

    @Transactional
    public LoginTokens createSession(User user) {

        if (!user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is inactive."
            );
        }

        String refreshToken = generateRefreshToken();

        RefreshToken entity = new RefreshToken();

        entity.setUser(user);
        entity.setTokenHash(hash(refreshToken));
        entity.setFamilyId(UUID.randomUUID());
        entity.setExpiresAt(
                LocalDateTime.now().plusDays(refreshExpirationDays)
        );

        repository.save(entity);

        return new LoginTokens(
                createAccessResponse(user),
                refreshToken
        );
    }

    // ==========================================
    // REFRESH SESSION
    // ==========================================

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public LoginTokens refresh(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw unauthorized();
        }

        RefreshToken oldToken = repository
                .findByHashForUpdate(hash(rawToken))
                .orElseThrow(AuthSessionService::unauthorized);

        // Detect refresh-token reuse.
        if (oldToken.getRevokedAt() != null) {

            repository.revokeFamily(oldToken.getFamilyId());

            throw unauthorized();
        }

        // Check expiration.
        if (!oldToken.getExpiresAt().isAfter(LocalDateTime.now())) {

            oldToken.setRevokedAt(LocalDateTime.now());

            throw unauthorized();
        }

        User user = oldToken.getUser();

        // Check account status.
        if (!user.isActive()) {

            repository.revokeFamily(oldToken.getFamilyId());

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is inactive."
            );
        }

        // Revoke previous refresh token.
        oldToken.setRevokedAt(LocalDateTime.now());

        // Generate replacement refresh token.
        String newRawToken = generateRefreshToken();

        RefreshToken replacement = new RefreshToken();

        replacement.setUser(user);
        replacement.setFamilyId(oldToken.getFamilyId());
        replacement.setTokenHash(hash(newRawToken));
        replacement.setExpiresAt(
                LocalDateTime.now().plusDays(refreshExpirationDays)
        );

        repository.save(replacement);

        return new LoginTokens(
                createAccessResponse(user),
                newRawToken
        );
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    @Transactional
    public void logout(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        repository.revokeByHash(hash(rawToken));
    }

    // ==========================================
    // ACCESS TOKEN RESPONSE
    // ==========================================

    private TokenResponse createAccessResponse(User user) {

        return new TokenResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpiration(),
                user.getRole().name()
        );
    }

    // ==========================================
    // GENERATE REFRESH TOKEN
    // ==========================================

    private String generateRefreshToken() {

        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // ==========================================
    // HASH REFRESH TOKEN
    // ==========================================

    private String hash(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            token.getBytes(StandardCharsets.UTF_8)
                    )
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to hash refresh token.",
                    exception
            );
        }
    }

    // ==========================================
    // UNAUTHORIZED EXCEPTION
    // ==========================================

    private static ResponseStatusException unauthorized() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token is invalid or expired. Please log in again."
        );
    }

    // ==========================================
    // LOGIN TOKENS RECORD
    // ==========================================

    public record LoginTokens(
            TokenResponse access,
            String refreshToken
    ) {}
}
