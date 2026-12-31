package com.neerfin.backend.inventory.repository;

import com.neerfin.backend.inventory.entity.ProductInventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductInventoryTransactionRepository extends JpaRepository<ProductInventoryTransaction, Long> {
    List<ProductInventoryTransaction> findAllByProduct_IdOrderByCreatedAtDescIdDesc(Long productId);
}
