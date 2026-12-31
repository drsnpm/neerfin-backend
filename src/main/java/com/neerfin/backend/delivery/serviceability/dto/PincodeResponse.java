package com.neerfin.backend.delivery.serviceability.dto;

import com.neerfin.backend.delivery.serviceability.entity.ServiceablePincode;
import java.time.LocalDateTime;

public class PincodeResponse {
    private Long id;
    private String postalCode;
    private String areaName;
    private String city;
    private String district;
    private String state;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private PincodeResponse(ServiceablePincode p) {
        id = p.getId();
        postalCode = p.getPostalCode();
        areaName = p.getAreaName();
        city = p.getCity();
        district = p.getDistrict();
        state = p.getState();
        isActive = p.getIsActive();
        createdAt = p.getCreatedAt();
        updatedAt = p.getUpdatedAt();
    }

    public static PincodeResponse from(ServiceablePincode p) { return new PincodeResponse(p); }
    public Long getId() { return id; }
    public String getPostalCode() { return postalCode; }
    public String getAreaName() { return areaName; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getState() { return state; }
    public Boolean getIsActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
