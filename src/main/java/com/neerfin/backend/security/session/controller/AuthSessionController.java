package com.neerfin.backend.security.session.controller;

import com.neerfin.backend.security.session.dto.TokenResponse;
import com.neerfin.backend.security.session.service.AuthSessionService;
import com.neerfin.backend.security.session.service.RefreshCookieService;
import com.neerfin.backend.user.entity.UserRole;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/session")
public class AuthSessionController {

    private final AuthSessionService sessionService;
    private final RefreshCookieService refreshCookieService;

    public AuthSessionController(
            AuthSessionService sessionService,
            RefreshCookieService refreshCookieService
    ) {
        this.sessionService = sessionService;
        this.refreshCookieService = refreshCookieService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @RequestParam UserRole role,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = getRefreshToken(request, role);

        AuthSessionService.LoginTokens tokens =
                sessionService.refresh(refreshToken);

        UserRole actualRole = UserRole.valueOf(tokens.access().role());
        refreshCookieService.set(response, actualRole, tokens.refreshToken());

        return ResponseEntity.ok(tokens.access());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestParam UserRole role,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        sessionService.logout(getRefreshToken(request, role));
        refreshCookieService.clear(response, role);

        return ResponseEntity.noContent().build();
    }

    private String getRefreshToken(
            HttpServletRequest request,
            UserRole role
    ) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        String expectedName = RefreshCookieService.cookieName(role);
        for (Cookie cookie : cookies) {
            if (expectedName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
