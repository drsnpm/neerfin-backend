
package com.neerfin.backend.category.browsing.controller;

import com.neerfin.backend.category.browsing.dto.AvailableCategoryResponse;
import com.neerfin.backend.category.browsing.service.CategoryBrowsingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryBrowsingController {

    private final CategoryBrowsingService categoryBrowsingService;

    public CategoryBrowsingController(
            CategoryBrowsingService categoryBrowsingService
    ) {
        this.categoryBrowsingService = categoryBrowsingService;
    }

    // --------------------------------------------------
    // GET CUSTOMER AVAILABLE CATEGORIES
    // --------------------------------------------------

    @GetMapping("/available")
    public ResponseEntity<List<AvailableCategoryResponse>>
    getAvailableCategories() {

        return ResponseEntity.ok(
                categoryBrowsingService.getAvailableCategories()
        );
    }
}
