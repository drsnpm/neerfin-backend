package com.neerfin.backend.order.entity;

import com.neerfin.backend.order.enums.OrderStatus;
import com.neerfin.backend.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="order_status_history", indexes=@Index(name="idx_order_status_history_order", columnList="order_id, created_at"))
public class OrderStatusHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="order_id", nullable=false) private Order order;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=30) private OrderStatus status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="changed_by_user_id") private User changedBy;
    @Column(length=255) private String note;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    protected OrderStatusHistory() {}
    public OrderStatusHistory(OrderStatus s, User u, String n){status=s;changedBy=u;note=n;}
    @PrePersist void create(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public void setOrder(Order v){order=v;}
    public OrderStatus getStatus(){return status;}
    public User getChangedBy(){return changedBy;}
    public String getNote(){return note;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
