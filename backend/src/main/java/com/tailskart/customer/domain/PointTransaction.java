package com.tailskart.customer.domain;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PointTransaction", uniqueConstraints = {
    @UniqueConstraint(name = "uq_point_reason_order", columnNames = {"reason", "orderId"}),
    @UniqueConstraint(name = "uq_point_reason_review", columnNames = {"reason", "reviewId"})
}, indexes = {
    @Index(name = "idx_point_customer_created", columnList = "customerId, createdAt")
})
public class PointTransaction {
    @Id
    private String id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private Integer points;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.PointReason reason;

    private String note;
    private String orderId;
    private String reviewId;
    private String actor;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public Enums.PointReason getReason() { return reason; }
    public void setReason(Enums.PointReason reason) { this.reason = reason; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public Instant getCreatedAt() { return createdAt; }
}
