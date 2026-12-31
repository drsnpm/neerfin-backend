
package com.neerfin.backend.security.jwt;

import com.neerfin.backend.security.handler.CustomAuthenticationEntryPoint;
import com.neerfin.backend.security.service.CustomUserDetailsService;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            CustomAuthenticationEntryPoint authenticationEntryPoint
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    // Do not process access tokens on OTP or session endpoints.
    // Refresh authentication is handled separately using the refresh cookie.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {
            rejectRequest(
                    request,
                    response,
                    new BadCredentialsException("Missing JWT token.")
            );
            return;
        }

        try {
            if (!jwtService.isTokenValid(token)) {
                rejectRequest(
                        request,
                        response,
                        new BadCredentialsException(
                                "Invalid or expired JWT token."
                        )
                );
                return;
            }

            String mobileNumber =
                    jwtService.extractMobileNumber(token);

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(mobileNumber);

            if (!userDetails.isEnabled()) {
                rejectRequest(
                        request,
                        response,
                        new BadCredentialsException(
                                "Account is inactive."
                        )
                );
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (
                JwtException |
                IllegalArgumentException |
                UsernameNotFoundException exception
        ) {
            rejectRequest(
                    request,
                    response,
                    new BadCredentialsException(
                            "Invalid JWT authentication.",
                            exception
                    )
            );
            return;
        }

        // Execute the remaining filters outside the JWT exception handler.
        filterChain.doFilter(request, response);
    }

    private void rejectRequest(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception exception
    ) throws IOException, ServletException {

        SecurityContextHolder.clearContext();

        authenticationEntryPoint.commence(
                request,
                response,
                new BadCredentialsException(
                        "Authentication failed.",
                        exception
                )
        );
    }
}
