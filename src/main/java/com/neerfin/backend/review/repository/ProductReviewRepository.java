package com.neerfin.backend.review.repository;

import com.neerfin.backend.review.entity.ProductReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    interface ProductRatingProjection {
        Long getProductId();
        Double getAverageRating();
        Long getReviewCount();
    }

    interface StarCountProjection {
        Short getRating();
        Long getCount();
    }

    @EntityGraph(attributePaths = {"customer"})
    Page<ProductReview> findAllByProduct_Id(Long productId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "product"})
    Optional<ProductReview> findByProduct_IdAndCustomer_Id(Long productId, Long customerId);

    @EntityGraph(attributePaths = {"customer", "product"})
    Optional<ProductReview> findByIdAndCustomer_Id(Long id, Long customerId);

    boolean existsByProduct_IdAndCustomer_Id(Long productId, Long customerId);

    @EntityGraph(attributePaths = {"customer", "product"})
    @Query("""
            select r from ProductReview r
            where (:productId is null or r.product.id = :productId)
              and (:rating is null or r.rating = :rating)
            """)
    Page<ProductReview> searchAdminReviews(
            @Param("productId") Long productId,
            @Param("rating") Short rating,
            Pageable pageable
    );

    @Query("""
            select r.product.id as productId,
                   avg(r.rating) as averageRating,
                   count(r) as reviewCount
            from ProductReview r
            where r.product.id in :productIds
            group by r.product.id
            """)
    List<ProductRatingProjection> summarizeRatingsByProductIds(
            @Param("productIds") Collection<Long> productIds
    );

    @Query("""
            select r.rating as rating, count(r) as count
            from ProductReview r
            where r.product.id = :productId
            group by r.rating
            """)
    List<StarCountProjection> countByStarForProduct(@Param("productId") Long productId);
}
