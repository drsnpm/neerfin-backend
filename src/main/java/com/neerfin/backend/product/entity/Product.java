
package com.neerfin.backend.product.entity;

import com.neerfin.backend.category.entity.Category;
import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import com.neerfin.backend.product.enums.SellingType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "selling_type", nullable = false, length = 20)
    private SellingType sellingType;

    @Column(name = "price_per_kg", precision = 12, scale = 2)
    private BigDecimal pricePerKg;

    @Column(name = "original_price_per_kg", precision = 12, scale = 2)
    private BigDecimal originalPricePerKg;

    @Column(name = "price_per_fish", precision = 12, scale = 2)
    private BigDecimal pricePerFish;

    @Column(name = "original_price_per_fish", precision = 12, scale = 2)
    private BigDecimal originalPricePerFish;

    @Column(name = "min_order_weight_grams")
    private Long minOrderWeightGrams;

    @Column(name = "weight_increment_grams")
    private Long weightIncrementGrams;

    @Column(name = "stock_weight_grams")
    private Long stockWeightGrams;

    @Column(name = "stock_fish_count")
    private Long stockFishCount;

    @Column(name = "min_fish_weight_grams")
    private Long minFishWeightGrams;

    @Column(name = "max_fish_weight_grams")
    private Long maxFishWeightGrams;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("displayOrder ASC, id ASC")
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("displayOrder ASC, id ASC")
    private List<ProductCuttingOption> cuttingOptions = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (isAvailable == null) {
            isAvailable = false;
        }

        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addImage(ProductImage image) {
        images.add(image);
        image.setProduct(this);
    }

    public void removeImage(ProductImage image) {
        images.remove(image);
        image.setProduct(null);
    }

    public void addCuttingOption(ProductCuttingOption option) {
        cuttingOptions.add(option);
        option.setProduct(this);
    }

    public void removeCuttingOption(ProductCuttingOption option) {
        cuttingOptions.remove(option);
        option.setProduct(null);
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SellingType getSellingType() {
        return sellingType;
    }

    public void setSellingType(SellingType sellingType) {
        this.sellingType = sellingType;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(BigDecimal pricePerKg) {
        this.pricePerKg = pricePerKg;
    }

    public BigDecimal getOriginalPricePerKg() {
        return originalPricePerKg;
    }

    public void setOriginalPricePerKg(BigDecimal originalPricePerKg) {
        this.originalPricePerKg = originalPricePerKg;
    }

    public BigDecimal getPricePerFish() {
        return pricePerFish;
    }

    public void setPricePerFish(BigDecimal pricePerFish) {
        this.pricePerFish = pricePerFish;
    }

    public BigDecimal getOriginalPricePerFish() {
        return originalPricePerFish;
    }

    public void setOriginalPricePerFish(BigDecimal originalPricePerFish) {
        this.originalPricePerFish = originalPricePerFish;
    }

    public Long getMinOrderWeightGrams() {
        return minOrderWeightGrams;
    }

    public void setMinOrderWeightGrams(Long minOrderWeightGrams) {
        this.minOrderWeightGrams = minOrderWeightGrams;
    }

    public Long getWeightIncrementGrams() {
        return weightIncrementGrams;
    }

    public void setWeightIncrementGrams(Long weightIncrementGrams) {
        this.weightIncrementGrams = weightIncrementGrams;
    }

    public Long getStockWeightGrams() {
        return stockWeightGrams;
    }

    public void setStockWeightGrams(Long stockWeightGrams) {
        this.stockWeightGrams = stockWeightGrams;
    }

    public Long getStockFishCount() {
        return stockFishCount;
    }

    public void setStockFishCount(Long stockFishCount) {
        this.stockFishCount = stockFishCount;
    }

    public Long getMinFishWeightGrams() {
        return minFishWeightGrams;
    }

    public void setMinFishWeightGrams(Long minFishWeightGrams) {
        this.minFishWeightGrams = minFishWeightGrams;
    }

    public Long getMaxFishWeightGrams() {
        return maxFishWeightGrams;
    }

    public void setMaxFishWeightGrams(Long maxFishWeightGrams) {
        this.maxFishWeightGrams = maxFishWeightGrams;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean available) {
        isAvailable = available;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<ProductImage> getImages() {
        return images;
    }

    public List<ProductCuttingOption> getCuttingOptions() {
        return cuttingOptions;
    }
}
