package com.neerfin.backend.inventory.service;

import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.inventory.dto.*;
import com.neerfin.backend.inventory.entity.ProductInventoryTransaction;
import com.neerfin.backend.inventory.enums.InventoryTransactionType;
import com.neerfin.backend.inventory.repository.ProductInventoryTransactionRepository;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.user.entity.*;
import com.neerfin.backend.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryService {
    private final ProductRepository products;
    private final ProductInventoryTransactionRepository transactions;
    private final UserRepository users;

    public InventoryService(ProductRepository p, ProductInventoryTransactionRepository t, UserRepository u) {
        products = p;
        transactions = t;
        users = u;
    }

    @Transactional
    public ProductInventoryTransactionResponse updateStock(Long id, ProductStockUpdateRequest r) {
        validate(r);
        Product p = products.findWithLockingById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        User actor = actor();
        long delta = switch (r.transactionType()) {
            case STOCK_IN -> r.quantity();
            case STOCK_OUT -> -r.quantity();
            case STOCK_ADJUSTMENT -> r.quantity();
        };
        try {
            if (p.getSellingType().isWeightBased()) {
                long n = Math.addExact(p.getStockWeightGrams(), delta);
                if (n < 0) throw bad("Insufficient stock: " + p.getStockWeightGrams() + " grams available.");
                p.setStockWeightGrams(n);
            } else {
                long n = Math.addExact(p.getStockFishCount(), delta);
                if (n < 0) throw bad("Insufficient stock: " + p.getStockFishCount() + " fish available.");
                p.setStockFishCount(n);
            }
        } catch (ArithmeticException e) {
            throw bad("Stock quantity exceeds the supported limit.");
        }
        return map(transactions.save(new ProductInventoryTransaction(p, r.transactionType(), delta, r.reason().trim(), actor)));
    }

    public List<ProductInventoryTransactionResponse> history(Long id) {
        if (!products.existsById(id)) throw new ResourceNotFoundException("Product not found: " + id);
        return transactions.findAllByProduct_IdOrderByCreatedAtDescIdDesc(id).stream().map(this::map).toList();
    }

    private void validate(ProductStockUpdateRequest r) {
        if (r == null || r.transactionType() == null || r.quantity() == null)
            throw bad("Transaction type and quantity are required.");
        if ((r.transactionType() == InventoryTransactionType.STOCK_IN || r.transactionType() == InventoryTransactionType.STOCK_OUT) && r.quantity() <= 0)
            throw bad("Stock in/out quantity must be greater than zero.");
        if (r.transactionType() == InventoryTransactionType.STOCK_ADJUSTMENT && r.quantity() == 0)
            throw bad("Stock adjustment cannot be zero.");
        if (r.reason() == null || r.reason().isBlank()) throw bad("Reason is required.");
    }

    private User actor() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a.getName() == null || "anonymousUser".equals(a.getName()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        User u = users.findByMobileNumber(a.getName()).orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));
        if (!u.isActive())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inactive users cannot update inventory.");
//        if (u.getRole() != UserRole.ADMIN && u.getRole() != UserRole.EMPLOYEE)
        if (u.getRole() != UserRole.ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins can update inventory.");
        return u;
    }

    private ProductInventoryTransactionResponse map(ProductInventoryTransaction t) {
        User u = t.getCreatedBy();
        return new ProductInventoryTransactionResponse(t.getId(), t.getProduct().getId(), t.getProduct().getName(),
                t.getTransactionType(), t.getQuantityDelta(), t.getReason(), u == null ? null : u.getId(), u == null ? null : u.getName(),
                u == null ? null : u.getMobileNumber(), t.getCreatedAt());
    }

    private ResponseStatusException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
    }
}
