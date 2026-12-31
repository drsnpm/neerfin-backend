package com.neerfin.backend.inventory.entity;

import com.neerfin.backend.inventory.enums.InventoryTransactionType;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_inventory_transactions")
public class ProductInventoryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 30)
    private InventoryTransactionType transactionType;
    @Column(name = "quantity_delta", nullable = false)
    private Long quantityDelta;
    @Column(length = 255)
    private String reason;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected ProductInventoryTransaction() {
    }

    public ProductInventoryTransaction(Product p, InventoryTransactionType t, Long d, String r, User u) {
        product = p;
        transactionType = t;
        quantityDelta = d;
        reason = r;
        createdBy = u;
    }

    @PrePersist
    void create() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public InventoryTransactionType getTransactionType() {
        return transactionType;
    }

    public Long getQuantityDelta() {
        return quantityDelta;
    }

    public String getReason() {
        return reason;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
