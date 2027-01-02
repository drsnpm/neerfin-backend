package com.neerfin.backend.customer.wishlist.repository;

import com.neerfin.backend.customer.wishlist.entity.WishlistItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    @EntityGraph(attributePaths = {"product", "product.category", "product.images"})
    List<WishlistItem> findAllByCustomer_IdOrderByCreatedAtDescIdDesc(Long customerId);

    @Query("select w.product.id from WishlistItem w where w.customer.id = :customerId")
    List<Long> findProductIdsByCustomerId(@Param("customerId") Long customerId);

    Optional<WishlistItem> findByCustomer_IdAndProduct_Id(Long customerId, Long productId);

    boolean existsByCustomer_IdAndProduct_Id(Long customerId, Long productId);

    void deleteByCustomer_IdAndProduct_Id(Long customerId, Long productId);
}
