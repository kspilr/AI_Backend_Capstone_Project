package com.bookworm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private Integer giftPointsRedeemed = 0;

    @Column(unique = true)
    private String transactionRef;

    @Column(nullable = false)
    private LocalDateTime initiatedAt = LocalDateTime.now();

    @Column
    private LocalDateTime completedAt;

    public Payment() {}

    public Payment(Order order, PaymentMethod method, Double amount, Integer giftPointsRedeemed, String transactionRef) {
        this.order = order;
        this.method = method;
        this.amount = amount;
        this.giftPointsRedeemed = giftPointsRedeemed;
        this.transactionRef = transactionRef;
        this.status = PaymentStatus.SUCCESS;
        this.completedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Integer getGiftPointsRedeemed() { return giftPointsRedeemed; }
    public void setGiftPointsRedeemed(Integer giftPointsRedeemed) { this.giftPointsRedeemed = giftPointsRedeemed; }

    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }

    public LocalDateTime getInitiatedAt() { return initiatedAt; }
    public void setInitiatedAt(LocalDateTime initiatedAt) { this.initiatedAt = initiatedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
