package com.neerfin.backend.cutting.dto;

import java.time.LocalDateTime;

public record CuttingTypeResponse(Long id, String name, Boolean isActive, LocalDateTime createdAt,
                                  LocalDateTime updatedAt) {
}
