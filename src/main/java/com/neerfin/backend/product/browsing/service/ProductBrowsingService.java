
package com.neerfin.backend.product.browsing.service;

import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import com.neerfin.backend.product.browsing.dto.ProductBrowseCuttingOptionResponse;
import com.neerfin.backend.product.browsing.dto.ProductBrowseImageResponse;
import com.neerfin.backend.product.browsing.dto.ProductBrowsePageResponse;
import com.neerfin.backend.product.browsing.dto.ProductBrowseResponse;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.entity.ProductImage;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.product.pricing.ProductPricing;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.review.service.ProductReviewService;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.jpa.domain.Specification;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProductBrowsingService {

    private final ProductRepository productRepository;
    private final ProductReviewService productReviewService;

    public ProductBrowsingService(
            ProductRepository productRepository,
            ProductReviewService productReviewService
    ) {
        this.productRepository = productRepository;
        this.productReviewService = productReviewService;
    }

    // --------------------------------------------------
    // BROWSE PRODUCTS
    // --------------------------------------------------

    public ProductBrowsePageResponse getProducts(
            int page,
            int size,
            String search,
            Long categoryId,
            SellingType sellingType,
            String sortBy,
            String direction
    ) {
        validatePagination(page, size);

        if (categoryId != null && categoryId <= 0) {
            throw badRequest("Category ID must be greater than zero.");
        }

        Sort sort = createSort(sortBy, direction);

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        Specification<Product> specification =
                buildCustomerProductSpecification(
                        search,
                        categoryId,
                        sellingType
                );

        Page<Product> productPage =
                productRepository.findAll(
                        specification,
                        pageable
                );

        List<Long> productIds = productPage.getContent()
                .stream()
                .map(Product::getId)
                .toList();

        Map<Long, ProductReviewService.RatingAggregate> ratings =
                productReviewService.getRatingAggregates(productIds);

        List<ProductBrowseResponse> products =
                productPage.getContent()
                        .stream()
                        .map(product -> mapToBrowseResponse(
                                product,
                                ratings.getOrDefault(
                                        product.getId(),
                                        ProductReviewService.RatingAggregate.EMPTY
                                )
                        ))
                        .toList();

        return new ProductBrowsePageResponse(
                products,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isFirst(),
                productPage.isLast()
        );
    }

    // --------------------------------------------------
    // GET PRODUCT DETAILS
    // --------------------------------------------------

    public ProductBrowseResponse getProductById(Long productId) {

        if (productId == null || productId <= 0) {
            throw badRequest("Invalid product ID.");
        }

        Specification<Product> specification =
                buildCustomerProductSpecification(
                        null,
                        null,
                        null
                ).and((root, query, cb) ->
                        cb.equal(root.get("id"), productId)
                );

        Product product = productRepository
                .findOne(specification)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found."
                        )
                );

        ProductReviewService.RatingAggregate rating =
                productReviewService
                        .getRatingAggregates(List.of(product.getId()))
                        .getOrDefault(
                                product.getId(),
                                ProductReviewService.RatingAggregate.EMPTY
                        );

        return mapToBrowseResponse(product, rating);
    }

    // --------------------------------------------------
    // CUSTOMER PRODUCT FILTERS
    // --------------------------------------------------

    private Specification<Product> buildCustomerProductSpecification(
            String search,
            Long categoryId,
            SellingType sellingType
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            Join<?, ?> category =
                    root.join("category", JoinType.INNER);

            // Active products only.
            predicates.add(
                    cb.isTrue(root.get("isActive"))
            );

            // Available products only.
            predicates.add(
                    cb.isTrue(root.get("isAvailable"))
            );

            // Products belonging to active categories only.
            predicates.add(
                    cb.isTrue(category.get("isActive"))
            );

            // Search name and description.
            if (search != null && !search.isBlank()) {

                String keyword = "%"
                        + search.trim().toLowerCase(Locale.ROOT)
                        + "%";

                predicates.add(
                        cb.or(
                                cb.like(
                                        cb.lower(root.get("name")),
                                        keyword
                                ),
                                cb.like(
                                        cb.lower(root.get("description")),
                                        keyword
                                )
                        )
                );
            }

            // Category filter.
            if (categoryId != null) {
                predicates.add(
                        cb.equal(
                                category.get("id"),
                                categoryId
                        )
                );
            }

            // Selling type filter.
            if (sellingType != null) {
                predicates.add(
                        cb.equal(
                                root.get("sellingType"),
                                sellingType
                        )
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    // --------------------------------------------------
    // PAGINATION VALIDATION
    // --------------------------------------------------

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw badRequest("Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw badRequest("Page size must be between 1 and 100.");
        }
    }

    // --------------------------------------------------
    // SORTING
    // --------------------------------------------------

    private Sort createSort(
            String sortBy,
            String direction
    ) {
        String field =
                sortBy == null || sortBy.isBlank()
                        ? "createdAt"
                        : sortBy.trim();

        if (!field.equals("name") && !field.equals("createdAt")) {
            throw badRequest(
                    "Invalid sort field. Allowed values: name, createdAt."
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(
                    direction == null || direction.isBlank()
                            ? "DESC"
                            : direction.trim()
            );
        } catch (IllegalArgumentException exception) {
            throw badRequest(
                    "Invalid sort direction. Use ASC or DESC."
            );
        }

        return Sort.by(sortDirection, field);
    }

    // --------------------------------------------------
    // MAP PRODUCT TO CUSTOMER RESPONSE
    // --------------------------------------------------

    private ProductBrowseResponse mapToBrowseResponse(
            Product product,
            ProductReviewService.RatingAggregate rating
    ) {
        List<ProductBrowseImageResponse> images =
                product.getImages()
                        .stream()
                        .map(this::mapImage)
                        .toList();

        List<ProductBrowseCuttingOptionResponse> cuttingOptions =
                product.getCuttingOptions()
                        .stream()
                        .filter(this::isVisibleCuttingOption)
                        .map(this::mapCuttingOption)
                        .toList();

        return new ProductBrowseResponse(
                product.getId(),

                product.getCategory().getId(),
                product.getCategory().getName(),

                product.getName(),
                product.getDescription(),

                product.getSellingType(),

                product.getPricePerKg(),
                product.getOriginalPricePerKg(),
                product.getPricePerFish(),
                product.getOriginalPricePerFish(),
                ProductPricing.calculateDiscountPercentage(product),

                rating.averageRating(),
                rating.reviewCount(),

                product.getMinOrderWeightGrams(),
                product.getWeightIncrementGrams(),

                product.getMinFishWeightGrams(),
                product.getMaxFishWeightGrams(),

                images,
                cuttingOptions
        );
    }

    // --------------------------------------------------
    // CHECK CUTTING OPTION VISIBILITY
    // --------------------------------------------------

    private boolean isVisibleCuttingOption(
            ProductCuttingOption option
    ) {
        return Boolean.TRUE.equals(option.getIsActive())
                && Boolean.TRUE.equals(
                option.getCuttingType().getIsActive()
        );
    }

    // --------------------------------------------------
    // MAP IMAGE
    // --------------------------------------------------

    private ProductBrowseImageResponse mapImage(
            ProductImage image
    ) {
        return new ProductBrowseImageResponse(
                image.getId(),
                image.getImageUrl(),
                image.getIsPrimary(),
                image.getDisplayOrder()
        );
    }

    // --------------------------------------------------
    // MAP CUTTING OPTION
    // --------------------------------------------------

    private ProductBrowseCuttingOptionResponse mapCuttingOption(
            ProductCuttingOption option
    ) {
        return new ProductBrowseCuttingOptionResponse(
                option.getId(),
                option.getCuttingType().getId(),
                option.getCuttingType().getName(),
                option.getAdditionalPrice(),
                option.getDisplayOrder()
        );
    }

    // --------------------------------------------------
    // BAD REQUEST
    // --------------------------------------------------

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}
