package com.neerfin.backend.customer.cart.repository;

import com.neerfin.backend.customer.cart.entity.CartItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    @Query("""
            SELECT ci
            FROM CartItem ci
            WHERE ci.cart.id = :cartId
            AND ci.product.id = :productId
            AND ci.cuttingOption.id = :cuttingOptionId
            """)
    Optional<CartItem> findMatchingItem(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId,
            @Param("cuttingOptionId") Long cuttingOptionId
    );

    @Query("""
            SELECT ci
            FROM CartItem ci
            WHERE ci.cart.id = :cartId
            AND ci.product.id = :productId
            AND ci.cuttingOption IS NULL
            """)
    Optional<CartItem> findMatchingItemWithoutCutting(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId
    );

    @Query("""
            SELECT DISTINCT ci
            FROM CartItem ci
            JOIN FETCH ci.product p
            LEFT JOIN FETCH ci.cuttingOption co
            LEFT JOIN FETCH co.cuttingType
            WHERE ci.cart.id = :cartId
            ORDER BY ci.id ASC
            """)
    List<CartItem> findAllForCart(
            @Param("cartId") Long cartId
    );

    @Query("""
            SELECT ci
            FROM CartItem ci
            JOIN FETCH ci.product p
            LEFT JOIN FETCH ci.cuttingOption co
            LEFT JOIN FETCH co.cuttingType
            JOIN ci.cart c
            JOIN c.customer u
            WHERE ci.id = :itemId
            AND u.id = :customerId
            """)
    Optional<CartItem> findByIdAndCustomer(
            @Param("itemId") Long itemId,
            @Param("customerId") Long customerId
    );

    @Query("""
            SELECT COALESCE(SUM(ci.quantity), 0)
            FROM CartItem ci
            WHERE ci.cart.id = :cartId
            AND ci.product.id = :productId
            """)
    Long sumQuantityByCartAndProduct(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId
    );

    @Query("""
            SELECT COUNT(ci)
            FROM CartItem ci
            WHERE ci.cart.id = :cartId
            AND ci.product.id = :productId
            AND ci.cuttingOption.id = :cuttingOptionId
            AND ci.id <> :excludedItemId
            """)
    long countDuplicateItem(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId,
            @Param("cuttingOptionId") Long cuttingOptionId,
            @Param("excludedItemId") Long excludedItemId
    );

    @Query("""
            SELECT COUNT(ci)
            FROM CartItem ci
            WHERE ci.cart.id = :cartId
            AND ci.product.id = :productId
            AND ci.cuttingOption IS NULL
            AND ci.id <> :excludedItemId
            """)
    long countDuplicateItemWithoutCutting(
            @Param("cartId") Long cartId,
            @Param("productId") Long productId,
            @Param("excludedItemId") Long excludedItemId
    );

    @Modifying
    @Query("""
            DELETE FROM CartItem ci
            WHERE ci.cart.id = :cartId
            """)
    void deleteAllByCartId(
            @Param("cartId") Long cartId
    );
}
