package com.bookworm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PLACED;

    @Column(nullable = false)
    private Double priceTotal;

    @Column(nullable = false)
    private Double tax;

    @Column(nullable = false)
    private Double deliveryCharge;

    @Column(nullable = false)
    private Double discount;

    @Column(nullable = false)
    private Integer giftPointsRedeemed = 0;

    @Column(nullable = false)
    private Double grandTotal;

    @Column
    private String couponCode;

    @Column(nullable = false)
    private LocalDateTime placedAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime cancelWindowExpiresAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;

    public Order() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Double getPriceTotal() { return priceTotal; }
    public void setPriceTotal(Double priceTotal) { this.priceTotal = priceTotal; }

    public Double getTax() { return tax; }
    public void setTax(Double tax) { this.tax = tax; }

    public Double getDeliveryCharge() { return deliveryCharge; }
    public void setDeliveryCharge(Double deliveryCharge) { this.deliveryCharge = deliveryCharge; }

    public Double getDiscount() { return discount; }
    public void setDiscount(Double discount) { this.discount = discount; }

    public Integer getGiftPointsRedeemed() { return giftPointsRedeemed; }
    public void setGiftPointsRedeemed(Integer giftPointsRedeemed) { this.giftPointsRedeemed = giftPointsRedeemed; }

    public Double getGrandTotal() { return grandTotal; }
    public void setGrandTotal(Double grandTotal) { this.grandTotal = grandTotal; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public LocalDateTime getPlacedAt() { return placedAt; }
    public void setPlacedAt(LocalDateTime placedAt) { this.placedAt = placedAt; }

    public LocalDateTime getCancelWindowExpiresAt() { return cancelWindowExpiresAt; }
    public void setCancelWindowExpiresAt(LocalDateTime cancelWindowExpiresAt) { this.cancelWindowExpiresAt = cancelWindowExpiresAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
}
