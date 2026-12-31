package com.neerfin.backend.delivery.serviceability.dto;

import jakarta.validation.constraints.NotNull;

public class PincodeStatusRequest {
    @NotNull(message = "Active status is required")
    private Boolean isActive;

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
