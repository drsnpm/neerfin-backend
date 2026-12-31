
package com.neerfin.backend.product.repository;

import com.neerfin.backend.product.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("""
            SELECT p
            FROM Product p
            WHERE p.id = :id
            """)
 Optional<Product> findWithLockingById(
         @Param("id") Long id
 );
}
