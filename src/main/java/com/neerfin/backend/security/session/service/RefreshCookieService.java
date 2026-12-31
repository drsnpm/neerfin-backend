
package com.neerfin.backend.security.session.service;

import jakarta.servlet.http.HttpServletResponse;

import com.neerfin.backend.user.entity.UserRole;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Locale;

@Service
public class RefreshCookieService {

    public static String cookieName(UserRole role) {
        return "refresh_" + role.name().toLowerCase(Locale.ROOT) + "_token";
    }

    private final boolean secureCookie;
    private final long refreshExpirationDays;

    public RefreshCookieService(
            @Value("${app.auth.cookie-secure:true}")
            boolean secureCookie,

            @Value("${app.jwt.refresh-expiration-days:30}")
            long refreshExpirationDays
    ) {
        this.secureCookie = secureCookie;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    // ==========================================
    // SET REFRESH TOKEN COOKIE
    // ==========================================

    public void set(
            HttpServletResponse response,
            UserRole role,
            String token
    ) {

        ResponseCookie cookie = ResponseCookie
                .from(cookieName(role), token)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofDays(refreshExpirationDays))
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
    }

    // ==========================================
    // CLEAR REFRESH TOKEN COOKIE
    // ==========================================

    public void clear(
            HttpServletResponse response,
            UserRole role
    ) {

        ResponseCookie cookie = ResponseCookie
                .from(cookieName(role), "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
    }
}
