package com.neerfin.backend.order.entity;

import com.neerfin.backend.product.enums.SellingType;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items", indexes = @Index(name = "idx_order_items_order", columnList = "order_id"))
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name="order_id", nullable=false) private Order order;
    @Column(name="product_id", nullable=false) private Long productId;
    @Column(name="product_name", nullable=false, length=150) private String productName;
    @Column(name="product_image_url", length=1000) private String productImageUrl;
    @Enumerated(EnumType.STRING) @Column(name="selling_type", nullable=false, length=20) private SellingType sellingType;
    @Column(nullable=false) private Long quantity;
    @Column(name="quantity_unit", nullable=false, length=20) private String quantityUnit;
    @Column(name="base_unit_price", nullable=false, precision=12, scale=2) private BigDecimal baseUnitPrice;
    @Column(name="cutting_option_id") private Long cuttingOptionId;
    @Column(name="cutting_name", length=100) private String cuttingName;
    @Column(name="cutting_price", nullable=false, precision=12, scale=2) private BigDecimal cuttingPrice;
    @Column(name="effective_unit_price", nullable=false, precision=12, scale=2) private BigDecimal effectiveUnitPrice;
    @Column(name="line_total", nullable=false, precision=12, scale=2) private BigDecimal lineTotal;
    public OrderItem() {}
    public void setOrder(Order v){order=v;} public Long getId(){return id;} public Long getProductId(){return productId;} public void setProductId(Long v){productId=v;}
    public String getProductName(){return productName;} public void setProductName(String v){productName=v;} public String getProductImageUrl(){return productImageUrl;} public void setProductImageUrl(String v){productImageUrl=v;} public SellingType getSellingType(){return sellingType;} public void setSellingType(SellingType v){sellingType=v;}
    public Long getQuantity(){return quantity;} public void setQuantity(Long v){quantity=v;} public String getQuantityUnit(){return quantityUnit;} public void setQuantityUnit(String v){quantityUnit=v;}
    public BigDecimal getBaseUnitPrice(){return baseUnitPrice;} public void setBaseUnitPrice(BigDecimal v){baseUnitPrice=v;} public Long getCuttingOptionId(){return cuttingOptionId;} public void setCuttingOptionId(Long v){cuttingOptionId=v;}
    public String getCuttingName(){return cuttingName;} public void setCuttingName(String v){cuttingName=v;} public BigDecimal getCuttingPrice(){return cuttingPrice;} public void setCuttingPrice(BigDecimal v){cuttingPrice=v;}
    public BigDecimal getEffectiveUnitPrice(){return effectiveUnitPrice;} public void setEffectiveUnitPrice(BigDecimal v){effectiveUnitPrice=v;} public BigDecimal getLineTotal(){return lineTotal;} public void setLineTotal(BigDecimal v){lineTotal=v;}
}
