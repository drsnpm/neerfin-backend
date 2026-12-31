
package com.neerfin.backend.category.browsing.service;

import com.neerfin.backend.category.browsing.dto.AvailableCategoryResponse;
import com.neerfin.backend.category.browsing.repository.CategoryBrowsingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryBrowsingService {

    private final CategoryBrowsingRepository categoryBrowsingRepository;

    public CategoryBrowsingService(
            CategoryBrowsingRepository categoryBrowsingRepository
    ) {
        this.categoryBrowsingRepository = categoryBrowsingRepository;
    }

    public List<AvailableCategoryResponse> getAvailableCategories() {

        return categoryBrowsingRepository.findAvailableCategories();
    }
}
