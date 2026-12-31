package com.neerfin.backend.cutting.entity;

import com.neerfin.backend.product.entity.Product;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_cutting_options")
public class ProductCuttingOption {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @ManyToOne(fetch = FetchType.LAZY, optional = false)
 @JoinColumn(name = "product_id", nullable = false)
 private Product product;

 @ManyToOne(fetch = FetchType.LAZY, optional = false)
 @JoinColumn(name = "cutting_type_id", nullable = false)
 private CuttingType cuttingType;

 @Column(name = "additional_price", nullable = false, precision = 12, scale = 2)
 private BigDecimal additionalPrice = BigDecimal.ZERO;

 @Column(name = "is_active", nullable = false)
 private Boolean isActive = true;

 @Column(name = "display_order", nullable = false)
 private Integer displayOrder = 0;

 @Column(name = "created_at", nullable = false, updatable = false)
 private LocalDateTime createdAt;

 @Column(name = "updated_at", nullable = false)
 private LocalDateTime updatedAt;

 protected ProductCuttingOption() {
 }

 public ProductCuttingOption(CuttingType type, BigDecimal price, Integer order) {
  cuttingType = type;
  additionalPrice = price;
  displayOrder = order;
 }

 @PrePersist
 void create() {
  LocalDateTime n = LocalDateTime.now();

  createdAt = n;
  updatedAt = n;

  if (additionalPrice == null) additionalPrice = BigDecimal.ZERO;
  if (isActive == null) isActive = true;
  if (displayOrder == null) displayOrder = 0;
 }

 @PreUpdate
 void update() {
  updatedAt = LocalDateTime.now();
 }

 public Long getId() {
  return id;
 }

 public Product getProduct() {
  return product;
 }

 public void setProduct(Product v) {
  product = v;
 }

 public CuttingType getCuttingType() {
  return cuttingType;
 }

 public void setCuttingType(CuttingType v) {
  cuttingType = v;
 }

 public BigDecimal getAdditionalPrice() {
  return additionalPrice;
 }

 public void setAdditionalPrice(BigDecimal v) {
  additionalPrice = v;
 }

 public Boolean getIsActive() {
  return isActive;
 }

 public void setIsActive(Boolean v) {
  isActive = v;
 }

 public Integer getDisplayOrder() {
  return displayOrder;
 }

 public void setDisplayOrder(Integer v) {
  displayOrder = v;
 }

 public LocalDateTime getCreatedAt() {
  return createdAt;
 }

 public LocalDateTime getUpdatedAt() {
  return updatedAt;
 }
}