package com.neerfin.backend.cutting.dto;

import jakarta.validation.constraints.NotNull;

public record CuttingTypeStatusRequest(@NotNull Boolean isActive) {
}
