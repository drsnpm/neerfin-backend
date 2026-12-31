package com.neerfin.backend.cutting.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record CuttingTypePageResponse(
        List<CuttingTypeResponse> cuttingTypes,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static CuttingTypePageResponse from(Page<CuttingTypeResponse> result) {
        return new CuttingTypePageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }
}
