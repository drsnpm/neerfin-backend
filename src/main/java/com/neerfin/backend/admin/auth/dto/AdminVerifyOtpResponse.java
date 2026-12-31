
package com.neerfin.backend.admin.auth.dto;

public class AdminVerifyOtpResponse {

    private boolean success;

    private String message;

    private String accessToken;

    private String tokenType;

    private long expiresIn;

    private String role;

    public AdminVerifyOtpResponse() {
    }

    public AdminVerifyOtpResponse(
            boolean success,
            String message,
            String accessToken,
            String tokenType,
            long expiresIn,
            String role
    ) {
        this.success = success;
        this.message = message;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.role = role;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
