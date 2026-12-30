package com.tailskart.order.domain;

import com.tailskart.customer.domain.Address;
import com.tailskart.customer.domain.Customer;
import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "\"Order\"", indexes = {
    @Index(name = "idx_order_customer_created", columnList = "customerId, createdAt"),
    @Index(name = "idx_order_status_created", columnList = "status, createdAt")
})
public class Order {
    @Id
    private String id;

    @org.hibernate.annotations.Generated
    @Column(unique = true, insertable = false, updatable = false, columnDefinition = "serial")
    private Integer seq;

    @Column(nullable = false)
    private String customerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customerId", insertable = false, updatable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.OrderStatus status = Enums.OrderStatus.PENDING_PAYMENT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.PaymentStatus paymentStatus = Enums.PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.ShippingSpeed shippingSpeed = Enums.ShippingSpeed.STANDARD;

    @Column(nullable = false)
    private Integer mrpTotal;

    @Column(nullable = false)
    private Integer subtotal;

    @Column(nullable = false)
    private Integer discount = 0;

    @Column(nullable = false)
    private Integer shippingFee = 0;

    @Column(nullable = false)
    private Integer total;

    private String couponCode;

    @Column(nullable = false)
    private Integer pointsRedeemed = 0;

    @Column(nullable = false)
    private Integer pointsEarned = 0;

    private String billingGstin;
    private String billingCompany;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String address = "{}";

    private String notes;

    @Column(unique = true)
    private String razorpayOrderId;

    private String razorpayPaymentId;
    private Instant placedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<OrderEvent> events = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getSeq() { return seq; }
    public void setSeq(Integer seq) { this.seq = seq; }
    public String getNumber() { return seq != null ? "TK-" + seq : id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public Customer getCustomer() { return customer; }
    public Enums.OrderStatus getStatus() { return status; }
    public void setStatus(Enums.OrderStatus status) { this.status = status; }
    public Enums.PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(Enums.PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public Enums.PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(Enums.PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public Enums.ShippingSpeed getShippingSpeed() { return shippingSpeed; }
    public void setShippingSpeed(Enums.ShippingSpeed shippingSpeed) { this.shippingSpeed = shippingSpeed; }
    public Integer getMrpTotal() { return mrpTotal; }
    public void setMrpTotal(Integer mrpTotal) { this.mrpTotal = mrpTotal; }
    public Integer getSubtotal() { return subtotal; }
    public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
    public Integer getDiscount() { return discount; }
    public void setDiscount(Integer discount) { this.discount = discount; }
    public Integer getShippingFee() { return shippingFee; }
    public void setShippingFee(Integer shippingFee) { this.shippingFee = shippingFee; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public Integer getPointsRedeemed() { return pointsRedeemed; }
    public void setPointsRedeemed(Integer pointsRedeemed) { this.pointsRedeemed = pointsRedeemed; }
    public Integer getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(Integer pointsEarned) { this.pointsEarned = pointsEarned; }
    public String getBillingGstin() { return billingGstin; }
    public void setBillingGstin(String billingGstin) { this.billingGstin = billingGstin; }
    public String getBillingCompany() { return billingCompany; }
    public void setBillingCompany(String billingCompany) { this.billingCompany = billingCompany; }
    @com.fasterxml.jackson.annotation.JsonRawValue
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }
    public Instant getPlacedAt() { return placedAt; }
    public void setPlacedAt(Instant placedAt) { this.placedAt = placedAt; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public List<OrderEvent> getEvents() { return events; }
    public void setEvents(List<OrderEvent> events) { this.events = events; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
