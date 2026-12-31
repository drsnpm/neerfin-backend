
package com.neerfin.backend.category.controller;

import com.neerfin.backend.category.dto.*;
import com.neerfin.backend.category.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/admin/categories")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class CategoryController {

    private final CategoryService categoryService;

    private static final Set<String> ALLOWED_PARAMETERS =
            Set.of("search", "activeOnly", "page", "size");

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Validate query parameter names.
    private void validateQueryParameters(HttpServletRequest request) {

        for (String parameter : request.getParameterMap().keySet()) {

            if (!ALLOWED_PARAMETERS.contains(parameter)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unknown query parameter: " + parameter
                );
            }
        }
    }

    // Create category
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryCreateRequest request
    ) {

        CategoryResponse response =
                categoryService.createCategory(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get categories with search, filter and pagination
    @GetMapping
    public ResponseEntity<CategoryPageResponse> getCategories(

            @RequestParam(required = false)
            @Size(max = 100, message = "Search cannot exceed 100 characters")
            String search,

            @RequestParam(required = false)
            Boolean activeOnly,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page cannot be negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size cannot exceed 100")
            int size,

            HttpServletRequest httpRequest
    ) {

        // Reject misspelled or unsupported query parameters.
        validateQueryParameters(httpRequest);

        // Normalize search input.
        String normalizedSearch =
                (search == null || search.isBlank())
                        ? null
                        : search.trim();

        CategoryPageResponse response =
                categoryService.getCategories(
                        normalizedSearch,
                        activeOnly,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }

    // Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                categoryService.getCategoryById(id)
        );
    }

    // Update category
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateRequest request
    ) {

        return ResponseEntity.ok(
                categoryService.updateCategory(id, request)
        );
    }

    // Activate or deactivate category
    @PatchMapping("/{id}/status")
    public ResponseEntity<CategoryResponse> updateCategoryStatus(
            @PathVariable Long id,
            @Valid @RequestBody CategoryStatusUpdateRequest request
    ) {

        return ResponseEntity.ok(
                categoryService.updateCategoryStatus(id, request)
        );
    }

    // Delete category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id
    ) {

        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}
