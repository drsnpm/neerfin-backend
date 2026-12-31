
package com.neerfin.backend.category.browsing.repository;

import com.neerfin.backend.category.browsing.dto.AvailableCategoryResponse;
import com.neerfin.backend.category.entity.Category;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface CategoryBrowsingRepository
        extends Repository<Category, Long> {

    @Query("""
            SELECT new com.neerfin.backend.category.browsing.dto.AvailableCategoryResponse(
                c.id,
                c.name
            )
            FROM Category c
            WHERE c.isActive = true

            AND EXISTS (
                SELECT p.id
                FROM Product p
                WHERE p.category = c
                AND p.isActive = true
                AND p.isAvailable = true
            )

            ORDER BY LOWER(c.name) ASC
            """)
    List<AvailableCategoryResponse> findAvailableCategories();
}
