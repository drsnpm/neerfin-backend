package com.neerfin.backend.customer.wishlist.service;

import com.neerfin.backend.customer.wishlist.dto.WishlistIdsResponse;
import com.neerfin.backend.customer.wishlist.dto.WishlistItemResponse;
import com.neerfin.backend.customer.wishlist.entity.WishlistItem;
import com.neerfin.backend.customer.wishlist.repository.WishlistItemRepository;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.entity.ProductImage;
import com.neerfin.backend.product.pricing.ProductPricing;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.review.service.ProductReviewService;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductReviewService reviewService;

    public WishlistService(
            WishlistItemRepository wishlistRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            ProductReviewService reviewService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.reviewService = reviewService;
    }

    public List<WishlistItemResponse> getWishlist(String mobileNumber) {
        User customer = findActiveCustomer(mobileNumber);
        List<WishlistItem> items = wishlistRepository
                .findAllByCustomer_IdOrderByCreatedAtDescIdDesc(customer.getId());

        List<Long> productIds = items.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .toList();

        Map<Long, ProductReviewService.RatingAggregate> ratings =
                reviewService.getRatingAggregates(productIds);

        return items.stream()
                .map(item -> toResponse(item, ratings.getOrDefault(
                        item.getProduct().getId(),
                        ProductReviewService.RatingAggregate.EMPTY
                )))
                .toList();
    }

    public WishlistIdsResponse getWishlistProductIds(String mobileNumber) {
        User customer = findActiveCustomer(mobileNumber);
        return new WishlistIdsResponse(
                wishlistRepository.findProductIdsByCustomerId(customer.getId())
        );
    }

    @Transactional
    public WishlistIdsResponse addProduct(Long productId, String mobileNumber) {
        validateProductId(productId);
        User customer = findActiveCustomer(mobileNumber);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        if (!Boolean.TRUE.equals(product.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This product is no longer available to save."
            );
        }

        if (!wishlistRepository.existsByCustomer_IdAndProduct_Id(customer.getId(), productId)) {
            wishlistRepository.save(new WishlistItem(customer, product));
        }

        return new WishlistIdsResponse(
                wishlistRepository.findProductIdsByCustomerId(customer.getId())
        );
    }

    @Transactional
    public WishlistIdsResponse removeProduct(Long productId, String mobileNumber) {
        validateProductId(productId);
        User customer = findActiveCustomer(mobileNumber);
        wishlistRepository.deleteByCustomer_IdAndProduct_Id(customer.getId(), productId);
        return new WishlistIdsResponse(
                wishlistRepository.findProductIdsByCustomerId(customer.getId())
        );
    }

    private User findActiveCustomer(String mobileNumber) {
        User customer = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Customer account not found."
                ));
        if (!customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Inactive accounts cannot access wishlist."
            );
        }
        return customer;
    }

    private void validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product ID.");
        }
    }

    private WishlistItemResponse toResponse(
            WishlistItem item,
            ProductReviewService.RatingAggregate rating
    ) {
        Product product = item.getProduct();
        String primaryImage = product.getImages().stream()
                .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                .map(ProductImage::getImageUrl)
                .findFirst()
                .orElseGet(() -> product.getImages().stream()
                        .map(ProductImage::getImageUrl)
                        .findFirst()
                        .orElse(null));

        boolean categoryActive = product.getCategory() != null
                && Boolean.TRUE.equals(product.getCategory().getIsActive());

        return new WishlistItemResponse(
                item.getId(),
                product.getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getName(),
                product.getSellingType(),
                product.getPricePerKg(),
                product.getOriginalPricePerKg(),
                product.getPricePerFish(),
                product.getOriginalPricePerFish(),
                ProductPricing.calculateDiscountPercentage(product),
                rating.averageRating(),
                rating.reviewCount(),
                primaryImage,
                Boolean.TRUE.equals(product.getIsAvailable()) && categoryActive,
                Boolean.TRUE.equals(product.getIsActive()) && categoryActive,
                item.getCreatedAt()
        );
    }
}
