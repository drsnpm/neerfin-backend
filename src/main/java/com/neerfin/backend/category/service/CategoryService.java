
package com.neerfin.backend.category.service;

import com.neerfin.backend.category.dto.*;
import com.neerfin.backend.category.entity.Category;
import com.neerfin.backend.category.repository.CategoryRepository;
import com.neerfin.backend.exception.ResourceAlreadyExistsException;
import com.neerfin.backend.exception.ResourceNotFoundException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Create category
    @Transactional
    public CategoryResponse createCategory(
            CategoryCreateRequest request
    ) {
        String name = normalizeName(request.getName());

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceAlreadyExistsException(
                    "Category already exists with name: " + name
            );
        }

        Category category = new Category(name);

        Category savedCategory = categoryRepository.save(category);

        return CategoryResponse.from(savedCategory);
    }

    // Get category by ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = findCategory(id);

        return CategoryResponse.from(category);
    }

    // Get categories with search, status filter and pagination

    @Transactional(readOnly = true)
    public CategoryPageResponse getCategories(
            String search,
            Boolean activeOnly,
            int page,
            int size
    ) {

        String normalizedSearch = normalizeSearch(search);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );

        Specification<Category> specification = (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Search category by name
            if (normalizedSearch != null) {

                String searchPattern = "%"
                        + normalizedSearch.toLowerCase(Locale.ROOT)
                        + "%";

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name")),
                                searchPattern
                        )
                );
            }

            // Filter by active/inactive status
            if (activeOnly != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("isActive"),
                                activeOnly
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };

        Page<CategoryResponse> categoryPage =
                categoryRepository.findAll(specification, pageable)
                        .map(CategoryResponse::from);

        return CategoryPageResponse.from(categoryPage);
    }


    // Update category
    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryUpdateRequest request
    ) {

        Category category = findCategory(id);

        String name = normalizeName(request.getName());

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(
                name,
                id
        )) {
            throw new ResourceAlreadyExistsException(
                    "Category already exists with name: " + name
            );
        }

        category.setName(name);

        Category updatedCategory = categoryRepository.save(category);

        return CategoryResponse.from(updatedCategory);
    }

    // Activate or deactivate category
    @Transactional
    public CategoryResponse updateCategoryStatus(
            Long id,
            CategoryStatusUpdateRequest request
    ) {

        Category category = findCategory(id);

        category.setIsActive(request.getIsActive());

        Category updatedCategory = categoryRepository.save(category);

        return CategoryResponse.from(updatedCategory);
    }

    // Delete category
    @Transactional
    public void deleteCategory(Long id) {

        Category category = findCategory(id);

        categoryRepository.delete(category);
    }

    // Find category or throw exception
    private Category findCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );
    }

    // Normalize category name
    private String normalizeName(String name) {

        return name.trim().replaceAll("\\s+", " ");
    }

    // Normalize optional search text
    private String normalizeSearch(String search) {

        if (search == null || search.isBlank()) {
            return null;
        }

        return search.trim();
    }
}
