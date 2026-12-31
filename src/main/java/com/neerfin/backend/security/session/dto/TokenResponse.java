package com.neerfin.backend.security.session.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String role
) {}