
package com.neerfin.backend.category.dto;

import jakarta.validation.constraints.NotNull;

public class CategoryStatusUpdateRequest {

    @NotNull(message = "Category status is required")
    private Boolean isActive;

    public CategoryStatusUpdateRequest() {
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
