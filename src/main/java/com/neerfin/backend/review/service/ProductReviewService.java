package com.neerfin.backend.review.service;

import com.neerfin.backend.exception.ResourceAlreadyExistsException;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.order.repository.OrderRepository;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.review.dto.*;
import com.neerfin.backend.review.entity.ProductReview;
import com.neerfin.backend.review.repository.ProductReviewRepository;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProductReviewService {

    public record RatingAggregate(double averageRating, long reviewCount) {
        public static final RatingAggregate EMPTY = new RatingAggregate(0.0, 0L);
    }

    private final ProductReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public ProductReviewService(
            ProductReviewRepository reviewRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // --------------------------------------------------
    // PUBLIC: GET PRODUCT REVIEWS + SUMMARY
    // --------------------------------------------------

    public ProductReviewPageResponse getProductReviews(Long productId, int page, int size) {
        validateProductId(productId);
        validatePagination(page, size);

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        Page<ProductReview> reviewPage = reviewRepository.findAllByProduct_Id(productId, pageable);
        ProductRatingSummaryResponse summary = getRatingSummary(productId);

        List<ProductReviewResponse> reviews = reviewPage.getContent()
                .stream()
                .map(this::toPublicResponse)
                .toList();

        return new ProductReviewPageResponse(
                summary,
                reviews,
                reviewPage.getNumber(),
                reviewPage.getSize(),
                reviewPage.getTotalElements(),
                reviewPage.getTotalPages(),
                reviewPage.isFirst(),
                reviewPage.isLast()
        );
    }

    public ProductRatingSummaryResponse getRatingSummary(Long productId) {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            counts.put(star, 0L);
        }

        long total = 0L;
        long weightedSum = 0L;

        for (ProductReviewRepository.StarCountProjection row
                : reviewRepository.countByStarForProduct(productId)) {
            int star = row.getRating();
            long count = row.getCount() == null ? 0L : row.getCount();
            counts.put(star, count);
            total += count;
            weightedSum += star * count;
        }

        double average = total == 0
                ? 0.0
                : BigDecimal.valueOf(weightedSum)
                        .divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP)
                        .doubleValue();

        return new ProductRatingSummaryResponse(average, total, counts);
    }

    /**
     * Batch-loads average ratings and counts for product listings without N+1 queries.
     */
    public Map<Long, RatingAggregate> getRatingAggregates(Collection<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }

        Map<Long, RatingAggregate> result = new HashMap<>();
        for (ProductReviewRepository.ProductRatingProjection row
                : reviewRepository.summarizeRatingsByProductIds(productIds)) {
            double avg = row.getAverageRating() == null
                    ? 0.0
                    : BigDecimal.valueOf(row.getAverageRating())
                            .setScale(1, RoundingMode.HALF_UP)
                            .doubleValue();
            long count = row.getReviewCount() == null ? 0L : row.getReviewCount();
            result.put(row.getProductId(), new RatingAggregate(avg, count));
        }
        return result;
    }

    // --------------------------------------------------
    // CUSTOMER: CHECK ELIGIBILITY
    // --------------------------------------------------

    public ReviewEligibilityResponse getEligibility(Long productId, String mobileNumber) {
        validateProductId(productId);
        User customer = findActiveCustomer(mobileNumber);

        boolean hasDeliveredOrder = orderRepository.existsDeliveredOrderForProduct(
                customer.getId(),
                productId
        );

        ProductReview existing = reviewRepository
                .findByProduct_IdAndCustomer_Id(productId, customer.getId())
                .orElse(null);

        boolean hasReviewed = existing != null;
        boolean canReview = hasDeliveredOrder && !hasReviewed;

        return new ReviewEligibilityResponse(
                canReview,
                hasDeliveredOrder,
                hasReviewed,
                existing != null ? toPublicResponse(existing) : null
        );
    }

    // --------------------------------------------------
    // CUSTOMER: CREATE REVIEW (VERIFIED PURCHASE)
    // --------------------------------------------------

    @Transactional
    public ProductReviewResponse createReview(ProductReviewRequest request, String mobileNumber) {
        User customer = findActiveCustomer(mobileNumber);

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found: " + request.productId()
                ));

        boolean hasDeliveredOrder = orderRepository.existsDeliveredOrderForProduct(
                customer.getId(),
                product.getId()
        );

        if (!hasDeliveredOrder) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can review this product only after your order has been delivered."
            );
        }

        if (reviewRepository.existsByProduct_IdAndCustomer_Id(product.getId(), customer.getId())) {
            throw new ResourceAlreadyExistsException(
                    "You have already reviewed this product. You can edit your existing review."
            );
        }

        ProductReview review = new ProductReview(
                product,
                customer,
                request.rating(),
                cleanComment(request.comment()),
                true
        );

        return toPublicResponse(reviewRepository.save(review));
    }

    // --------------------------------------------------
    // CUSTOMER: UPDATE OWN REVIEW
    // --------------------------------------------------

    @Transactional
    public ProductReviewResponse updateReview(
            Long reviewId,
            ProductReviewUpdateRequest request,
            String mobileNumber
    ) {
        User customer = findActiveCustomer(mobileNumber);

        ProductReview review = reviewRepository
                .findByIdAndCustomer_Id(reviewId, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));

        review.setRating(request.rating());
        review.setComment(cleanComment(request.comment()));

        return toPublicResponse(reviewRepository.save(review));
    }

    // --------------------------------------------------
    // CUSTOMER: DELETE OWN REVIEW
    // --------------------------------------------------

    @Transactional
    public void deleteMyReview(Long reviewId, String mobileNumber) {
        User customer = findActiveCustomer(mobileNumber);

        ProductReview review = reviewRepository
                .findByIdAndCustomer_Id(reviewId, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));

        reviewRepository.delete(review);
    }

    // --------------------------------------------------
    // ADMIN: LIST & MODERATE REVIEWS
    // --------------------------------------------------

    public AdminReviewPageResponse getAdminReviews(
            Long productId,
            Short rating,
            int page,
            int size
    ) {
        validatePagination(page, size);

        if (productId != null && productId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product ID.");
        }

        if (rating != null && (rating < 1 || rating > 5)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5.");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        Page<ProductReview> reviewPage = reviewRepository.searchAdminReviews(productId, rating, pageable);

        List<AdminProductReviewResponse> reviews = reviewPage.getContent()
                .stream()
                .map(this::toAdminResponse)
                .toList();

        return new AdminReviewPageResponse(
                reviews,
                reviewPage.getNumber(),
                reviewPage.getSize(),
                reviewPage.getTotalElements(),
                reviewPage.getTotalPages(),
                reviewPage.isFirst(),
                reviewPage.isLast()
        );
    }

    @Transactional
    public void deleteReviewByAdmin(Long reviewId) {
        if (reviewId == null || reviewId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid review ID.");
        }
        ProductReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        reviewRepository.delete(review);
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private User findActiveCustomer(String mobileNumber) {
        User customer = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Customer account not found."
                ));
        if (!customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Inactive accounts cannot submit reviews."
            );
        }
        return customer;
    }

    private void validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product ID.");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be between 1 and 50."
            );
        }
    }

    private String cleanComment(String comment) {
        if (comment == null || comment.isBlank()) {
            return null;
        }
        return comment.trim();
    }

    private ProductReviewResponse toPublicResponse(ProductReview review) {
        String name = review.getCustomer().getName();
        String displayName = (name == null || name.isBlank()) ? "Verified Customer" : name.trim();

        return new ProductReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                displayName,
                review.getRating(),
                review.getComment(),
                Boolean.TRUE.equals(review.getIsVerifiedPurchase()),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    private AdminProductReviewResponse toAdminResponse(ProductReview review) {
        return new AdminProductReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getCustomer().getId(),
                review.getCustomer().getName(),
                review.getCustomer().getMobileNumber(),
                review.getRating(),
                review.getComment(),
                Boolean.TRUE.equals(review.getIsVerifiedPurchase()),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
