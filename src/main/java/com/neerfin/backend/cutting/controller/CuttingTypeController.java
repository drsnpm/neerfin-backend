
package com.neerfin.backend.cutting.controller;

import com.neerfin.backend.cutting.dto.*;
import com.neerfin.backend.cutting.service.CuttingTypeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

@RestController
@RequestMapping("/api/admin/cutting-types")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class CuttingTypeController {

    private final CuttingTypeService service;

    public CuttingTypeController(CuttingTypeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuttingTypeResponse create(
            @Valid @RequestBody CuttingTypeRequest request
    ) {
        return service.create(request);
    }

    @GetMapping
    public CuttingTypePageResponse getAll(
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) String search,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam Map<String, String> allParams
    ) {
        Set<String> allowedParams = Set.of(
                "activeOnly",
                "search",
                "page",
                "size"
        );

        Set<String> unknownParams = new HashSet<>(allParams.keySet());
        unknownParams.removeAll(allowedParams);

        if (!unknownParams.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unknown query parameter(s): " + unknownParams
            );
        }

        return service.getAll(activeOnly, search, page, size);
    }

    @GetMapping("/{id}")
    public CuttingTypeResponse getById(
            @PathVariable @Min(1) Long id
    ) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public CuttingTypeResponse update(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody CuttingTypeRequest request
    ) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public CuttingTypeResponse status(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody CuttingTypeStatusRequest request
    ) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable @Min(1) Long id
    ) {
        service.delete(id);
    }
}
