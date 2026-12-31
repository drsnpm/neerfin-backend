
package com.neerfin.backend.category.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public class CategoryPageResponse {

    private List<CategoryResponse> categories;

    private int page;
    private int size;

    private long totalElements;
    private int totalPages;

    private boolean last;

    public CategoryPageResponse(
            List<CategoryResponse> categories,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {
        this.categories = categories;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.last = last;
    }

    public static CategoryPageResponse from(
            Page<CategoryResponse> categoryPage
    ) {
        return new CategoryPageResponse(
                categoryPage.getContent(),
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalElements(),
                categoryPage.getTotalPages(),
                categoryPage.isLast()
        );
    }

    public List<CategoryResponse> getCategories() {
        return categories;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isLast() {
        return last;
    }
}
