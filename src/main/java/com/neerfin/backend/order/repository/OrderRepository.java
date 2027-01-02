package com.neerfin.backend.order.repository;

import com.neerfin.backend.order.entity.Order;
import com.neerfin.backend.order.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByIdAndCustomer_Id(Long id, Long customerId);
    Page<Order> findAllByCustomer_Id(Long customerId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id and o.customer.id = :customerId")
    Optional<Order> findByIdAndCustomerIdForUpdate(
            @Param("id") Long id, @Param("customerId") Long customerId);

    @Query("""
            select o from Order o
            where (:status is null or o.status = :status)
              and (:keyword is null
                   or lower(o.orderNumber) like :keyword
                   or lower(o.customerMobile) like :keyword
                   or lower(o.customerName) like :keyword)
            """)
    Page<Order> searchAdminOrders(@Param("status") OrderStatus status,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);

    @Query("""
            select count(o) > 0 from Order o
            join o.items i
            where o.customer.id = :customerId
              and o.status = com.neerfin.backend.order.enums.OrderStatus.DELIVERED
              and i.productId = :productId
            """)
    boolean existsDeliveredOrderForProduct(
            @Param("customerId") Long customerId,
            @Param("productId") Long productId
    );
}
