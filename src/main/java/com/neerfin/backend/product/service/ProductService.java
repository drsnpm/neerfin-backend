
package com.neerfin.backend.product.service;

import com.neerfin.backend.category.entity.Category;
import com.neerfin.backend.category.repository.CategoryRepository;
import com.neerfin.backend.cutting.entity.CuttingType;
import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import com.neerfin.backend.cutting.repository.CuttingTypeRepository;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.product.dto.*;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.entity.ProductImage;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.product.pricing.ProductPricing;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.product.validation.OrderWeightRules;

import jakarta.persistence.EntityManager;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CuttingTypeRepository cuttingTypeRepository;
    private final EntityManager entityManager;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            CuttingTypeRepository cuttingTypeRepository,
            EntityManager entityManager
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cuttingTypeRepository = cuttingTypeRepository;
        this.entityManager = entityManager;
    }

    // --------------------------------------------------
    // CREATE PRODUCT
    // --------------------------------------------------

    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {

        validatePrice(
                request.sellingType(),
                request.pricePerKg(),
                request.pricePerFish()
        );

        validateOriginalPrice(
                request.sellingType(),
                request.pricePerKg(),
                request.originalPricePerKg(),
                request.pricePerFish(),
                request.originalPricePerFish()
        );

        validateOrderWeightRules(
                request.sellingType(),
                request.minOrderWeightGrams(),
                request.weightIncrementGrams()
        );

        validateFishWeightRange(
                request.sellingType(),
                request.minFishWeightGrams(),
                request.maxFishWeightGrams()
        );

        validateImages(request.images());

        Product product = new Product();

        product.setCategory(activeCategory(request.categoryId()));
        product.setName(request.name().trim());
        product.setDescription(clean(request.description()));

        product.setSellingType(request.sellingType());

        product.setPricePerKg(request.pricePerKg());
        product.setOriginalPricePerKg(
                ProductPricing.normalizeOriginalPrice(
                        request.pricePerKg(),
                        request.originalPricePerKg()
                )
        );
        product.setPricePerFish(request.pricePerFish());
        product.setOriginalPricePerFish(
                ProductPricing.normalizeOriginalPrice(
                        request.pricePerFish(),
                        request.originalPricePerFish()
                )
        );

        product.setMinOrderWeightGrams(request.minOrderWeightGrams());
        product.setWeightIncrementGrams(request.weightIncrementGrams());

        product.setMinFishWeightGrams(request.minFishWeightGrams());
        product.setMaxFishWeightGrams(request.maxFishWeightGrams());

        if (request.sellingType().isWeightBased()) {
            product.setStockWeightGrams(0L);
            product.setStockFishCount(null);
        } else {
            product.setStockWeightGrams(null);
            product.setStockFishCount(0L);
        }

        product.setIsActive(true);
        product.setIsAvailable(false);

        replaceImages(product, request.images());
        syncCuttingOptions(product, request.cuttingOptions());

        return map(productRepository.save(product));
    }

    // --------------------------------------------------
    // GET ALL PRODUCTS
    // --------------------------------------------------

    public ProductPageResponse getAllProducts(
            int page,
            int size,
            String search,
            Long categoryId,
            SellingType sellingType,
            Boolean available,
            Boolean active
    ) {
        validatePage(page, size);

        if (categoryId != null && categoryId <= 0) {
            throw bad("Category ID must be greater than zero.");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<Product> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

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

            if (categoryId != null) {
                predicates.add(
                        cb.equal(
                                root.get("category").get("id"),
                                categoryId
                        )
                );
            }

            if (sellingType != null) {
                predicates.add(
                        cb.equal(
                                root.get("sellingType"),
                                sellingType
                        )
                );
            }

            if (available != null) {
                predicates.add(
                        cb.equal(
                                root.get("isAvailable"),
                                available
                        )
                );
            }

            if (active != null) {
                predicates.add(
                        cb.equal(
                                root.get("isActive"),
                                active
                        )
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };

        Page<Product> productPage =
                productRepository.findAll(specification, pageable);

        List<ProductResponse> products =
                productPage.getContent()
                        .stream()
                        .map(this::map)
                        .toList();

        return new ProductPageResponse(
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
    // GET PRODUCT BY ID
    // --------------------------------------------------

    public ProductResponse getProductById(Long id) {
        return map(findProduct(id));
    }

    // --------------------------------------------------
    // UPDATE PRODUCT
    // --------------------------------------------------

    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductUpdateRequest request
    ) {
        Product product = findProductForUpdate(id);

        if (product.getSellingType() != request.sellingType()) {
            throw bad(
                    "Selling type cannot be changed after creation " +
                            "because stock is recorded in its original unit."
            );
        }

        validatePrice(
                request.sellingType(),
                request.pricePerKg(),
                request.pricePerFish()
        );

        validateOriginalPrice(
                request.sellingType(),
                request.pricePerKg(),
                request.originalPricePerKg(),
                request.pricePerFish(),
                request.originalPricePerFish()
        );

        validateOrderWeightRules(
                request.sellingType(),
                request.minOrderWeightGrams(),
                request.weightIncrementGrams()
        );

        validateFishWeightRange(
                request.sellingType(),
                request.minFishWeightGrams(),
                request.maxFishWeightGrams()
        );

        validateImages(request.images());

        product.setCategory(activeCategory(request.categoryId()));
        product.setName(request.name().trim());
        product.setDescription(clean(request.description()));

        product.setPricePerKg(request.pricePerKg());
        product.setOriginalPricePerKg(
                ProductPricing.normalizeOriginalPrice(
                        request.pricePerKg(),
                        request.originalPricePerKg()
                )
        );
        product.setPricePerFish(request.pricePerFish());
        product.setOriginalPricePerFish(
                ProductPricing.normalizeOriginalPrice(
                        request.pricePerFish(),
                        request.originalPricePerFish()
                )
        );

        product.setMinOrderWeightGrams(request.minOrderWeightGrams());
        product.setWeightIncrementGrams(request.weightIncrementGrams());

        product.setMinFishWeightGrams(request.minFishWeightGrams());
        product.setMaxFishWeightGrams(request.maxFishWeightGrams());

        replaceImages(product, request.images());
        syncCuttingOptions(product, request.cuttingOptions());

        return map(product);
    }

    // --------------------------------------------------
    // UPDATE PRODUCT ACTIVE STATUS
    // --------------------------------------------------

    @Transactional
    public ProductResponse updateProductStatus(
            Long id,
            ProductStatusUpdateRequest request
    ) {
        Product product = findProductForUpdate(id);

        product.setIsActive(request.isActive());

        if (Boolean.FALSE.equals(request.isActive())) {
            product.setIsAvailable(false);
        }

        return map(product);
    }

    // --------------------------------------------------
    // UPDATE PRODUCT AVAILABILITY
    // --------------------------------------------------

    @Transactional
    public ProductResponse updateProductAvailability(
            Long id,
            ProductAvailabilityUpdateRequest request
    ) {
        Product product = findProductForUpdate(id);

        if (Boolean.TRUE.equals(request.isAvailable())) {

            if (!Boolean.TRUE.equals(product.getIsActive())) {
                throw bad("An inactive product cannot be made available.");
            }

            boolean hasStock;

            if (product.getSellingType().isWeightBased()) {
                hasStock = product.getStockWeightGrams() != null
                        && product.getStockWeightGrams() > 0;
            } else {
                hasStock = product.getStockFishCount() != null
                        && product.getStockFishCount() > 0;
            }

            if (!hasStock) {
                throw bad("Product cannot be made available without stock.");
            }
        }

        product.setIsAvailable(request.isAvailable());

        return map(product);
    }

    // --------------------------------------------------
    // SOFT DELETE PRODUCT
    // --------------------------------------------------

    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProductForUpdate(id);

        product.setIsActive(false);
        product.setIsAvailable(false);
    }

    // --------------------------------------------------
    // VALIDATE PRICE
    // --------------------------------------------------

    private void validatePrice(
            SellingType sellingType,
            BigDecimal pricePerKg,
            BigDecimal pricePerFish
    ) {
        if (sellingType == null) {
            throw bad("Selling type is required.");
        }

        if (sellingType.isWeightBased()) {

            if (pricePerKg == null
                    || pricePerKg.signum() <= 0
                    || pricePerFish != null) {

                throw bad(
                        sellingType + " products require positive pricePerKg " +
                                "and null pricePerFish."
                );
            }

        } else {

            if (pricePerFish == null
                    || pricePerFish.signum() <= 0
                    || pricePerKg != null) {

                throw bad(
                        "WHOLE_FISH products require positive pricePerFish " +
                                "and null pricePerKg."
                );
            }
        }
    }

    // --------------------------------------------------
    // VALIDATE ORIGINAL (BEFORE-DISCOUNT) PRICE
    // --------------------------------------------------

    private void validateOriginalPrice(
            SellingType sellingType,
            BigDecimal pricePerKg,
            BigDecimal originalPricePerKg,
            BigDecimal pricePerFish,
            BigDecimal originalPricePerFish
    ) {
        String error = ProductPricing.validateOriginalPrice(
                sellingType,
                pricePerKg,
                originalPricePerKg,
                pricePerFish,
                originalPricePerFish
        );
        if (error != null) {
            throw bad(error);
        }
    }

    // --------------------------------------------------
    // VALIDATE ORDER WEIGHT RULES
    // --------------------------------------------------

    private void validateOrderWeightRules(
            SellingType sellingType,
            Long minOrderWeightGrams,
            Long weightIncrementGrams
    ) {
        String error = OrderWeightRules.validateProductConfig(
                sellingType,
                minOrderWeightGrams,
                weightIncrementGrams
        );
        if (error != null) {
            throw bad(error);
        }
    }

    // --------------------------------------------------
    // VALIDATE FISH WEIGHT RANGE
    // --------------------------------------------------

    private void validateFishWeightRange(
            SellingType sellingType,
            Long minWeight,
            Long maxWeight
    ) {
        if (sellingType.isWeightBased()) {

            if (minWeight != null || maxWeight != null) {
                throw bad(
                        sellingType + " products must not have individual fish weight ranges."
                );
            }

            return;
        }

        if (minWeight == null || maxWeight == null) {
            throw bad(
                    "WHOLE_FISH products require minimum and maximum fish weight."
            );
        }

        if (minWeight <= 0 || maxWeight <= 0) {
            throw bad("Fish weight must be greater than zero.");
        }

        if (maxWeight < minWeight) {
            throw bad(
                    "Maximum fish weight must be greater than or equal to minimum fish weight."
            );
        }
    }

    // --------------------------------------------------
    // VALIDATE IMAGES
    // --------------------------------------------------

    private void validateImages(List<ProductImageRequest> images) {

        if (images == null || images.isEmpty()) {
            throw bad("At least one product image is required.");
        }

        if (images.stream().anyMatch(Objects::isNull)) {
            throw bad("Image entries cannot be null.");
        }

        long primaryCount = images.stream()
                .filter(image -> Boolean.TRUE.equals(image.isPrimary()))
                .count();

        if (primaryCount != 1) {
            throw bad("Exactly one image must be primary.");
        }

        for (ProductImageRequest image : images) {

            if (image.imageUrl() == null || image.imageUrl().isBlank()) {
                throw bad("Image URL cannot be empty.");
            }

            if (image.displayOrder() == null || image.displayOrder() < 0) {
                throw bad("Image display order cannot be negative.");
            }
        }
    }

    // --------------------------------------------------
    // REPLACE PRODUCT IMAGES
    // --------------------------------------------------

    private void replaceImages(
            Product product,
            List<ProductImageRequest> requests
    ) {
        if (product.getId() != null) {

            // Release the existing primary-image unique index first.
            for (ProductImage oldImage : product.getImages()) {
                oldImage.setIsPrimary(false);
            }

            entityManager.flush();
        }

        // Remove existing images.
        for (ProductImage oldImage :
                new ArrayList<>(product.getImages())) {

            product.removeImage(oldImage);
        }

        if (product.getId() != null) {
            entityManager.flush();
        }

        // Add replacement images.
        for (ProductImageRequest request : requests) {

            ProductImage image = new ProductImage(
                    request.imageUrl().trim(),
                    request.isPrimary(),
                    request.displayOrder()
            );

            product.addImage(image);
        }
    }

    // --------------------------------------------------
    // SYNCHRONIZE PRODUCT CUTTING OPTIONS
    // --------------------------------------------------

    private void syncCuttingOptions(
            Product product,
            List<ProductCuttingOptionRequest> requests
    ) {
        if (requests == null) {
            throw bad(
                    "Supply cuttingOptions as an array. " +
                            "Use [] if no cutting is offered."
            );
        }

        Map<Long, ProductCuttingOption> existingOptions =
                new HashMap<>();

        for (ProductCuttingOption option : product.getCuttingOptions()) {
            existingOptions.put(
                    option.getCuttingType().getId(),
                    option
            );
        }

        Set<Long> selectedTypeIds = new HashSet<>();

        for (ProductCuttingOptionRequest request : requests) {

            if (request == null) {
                throw bad("Cutting option entries cannot be null.");
            }

            Long cuttingTypeId = request.cuttingTypeId();

            if (cuttingTypeId == null || cuttingTypeId <= 0) {
                throw bad("Invalid cutting type ID.");
            }

            if (!selectedTypeIds.add(cuttingTypeId)) {
                throw bad(
                        "A cutting type can be selected only once per product."
                );
            }

            CuttingType cuttingType = cuttingTypeRepository
                    .findById(cuttingTypeId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Cutting type not found: " + cuttingTypeId
                            )
                    );

            ProductCuttingOption existingOption =
                    existingOptions.remove(cuttingTypeId);

            if (!Boolean.TRUE.equals(cuttingType.getIsActive())
                    && existingOption == null) {

                throw bad(
                        "Inactive cutting types cannot be newly assigned: "
                                + cuttingType.getName()
                );
            }

            if (existingOption == null) {

                ProductCuttingOption newOption =
                        new ProductCuttingOption(
                                cuttingType,
                                request.additionalPrice(),
                                request.displayOrder()
                        );

                product.addCuttingOption(newOption);

            } else {

                existingOption.setCuttingType(cuttingType);
                existingOption.setAdditionalPrice(
                        request.additionalPrice()
                );
                existingOption.setDisplayOrder(
                        request.displayOrder()
                );
                existingOption.setIsActive(true);
            }
        }

        // Remove options omitted from the update request.
        for (ProductCuttingOption removedOption :
                existingOptions.values()) {

            product.removeCuttingOption(removedOption);
        }
    }

    // --------------------------------------------------
    // FIND ACTIVE CATEGORY
    // --------------------------------------------------

    private Category activeCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found: " + id
                        )
                );

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw bad("Selected category is inactive.");
        }

        return category;
    }

    // --------------------------------------------------
    // FIND PRODUCT
    // --------------------------------------------------

    private Product findProduct(Long id) {

        if (id == null || id <= 0) {
            throw bad("Invalid product ID.");
        }

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found: " + id
                        )
                );
    }

    // --------------------------------------------------
    // FIND PRODUCT WITH WRITE LOCK
    // --------------------------------------------------

    private Product findProductForUpdate(Long id) {

        if (id == null || id <= 0) {
            throw bad("Invalid product ID.");
        }

        return productRepository.findWithLockingById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found: " + id
                        )
                );
    }

    // --------------------------------------------------
    // VALIDATE PAGINATION
    // --------------------------------------------------

    private void validatePage(int page, int size) {

        if (page < 0) {
            throw bad("Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw bad("Page size must be between 1 and 100.");
        }
    }

    // --------------------------------------------------
    // CLEAN DESCRIPTION
    // --------------------------------------------------

    private String clean(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    // --------------------------------------------------
    // BAD REQUEST
    // --------------------------------------------------

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // --------------------------------------------------
    // MAP PRODUCT RESPONSE
    // --------------------------------------------------

    private ProductResponse map(Product product) {

        List<ProductImageResponse> images =
                product.getImages()
                        .stream()
                        .map(image ->
                                new ProductImageResponse(
                                        image.getId(),
                                        image.getImageUrl(),
                                        image.getIsPrimary(),
                                        image.getDisplayOrder(),
                                        image.getCreatedAt()
                                )
                        )
                        .toList();

        List<ProductCuttingOptionResponse> cuttingOptions =
                product.getCuttingOptions()
                        .stream()
                        .map(ProductService::mapCuttingOption)
                        .toList();

        return new ProductResponse(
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

                product.getMinOrderWeightGrams(),
                product.getWeightIncrementGrams(),

                product.getMinFishWeightGrams(),
                product.getMaxFishWeightGrams(),

                product.getStockWeightGrams(),
                product.getStockFishCount(),

                product.getIsAvailable(),
                product.getIsActive(),

                images,
                cuttingOptions,

                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    // --------------------------------------------------
    // MAP CUTTING OPTION RESPONSE
    // --------------------------------------------------

    public static ProductCuttingOptionResponse mapCuttingOption(
            ProductCuttingOption option
    ) {
        CuttingType cuttingType = option.getCuttingType();

        return new ProductCuttingOptionResponse(
                option.getId(),

                cuttingType.getId(),
                cuttingType.getName(),
                cuttingType.getIsActive(),

                option.getAdditionalPrice(),
                option.getIsActive(),
                option.getDisplayOrder(),

                option.getCreatedAt(),
                option.getUpdatedAt()
        );
    }
}
