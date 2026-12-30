package com.tailskart.catalog.domain;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "StockMovement", indexes = {
    @Index(name = "idx_stock_movement_variant", columnList = "variantId, createdAt")
})
public class StockMovement {
    @Id
    private String id;

    @Column(nullable = false)
    private String variantId;

    @Column(nullable = false)
    private Integer delta;

    @Column(nullable = false)
    private Integer balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.StockReason reason;

    private String note;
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
    public String getVariantId() { return variantId; }
    public void setVariantId(String variantId) { this.variantId = variantId; }
    public Integer getDelta() { return delta; }
    public void setDelta(Integer delta) { this.delta = delta; }
    public Integer getBalance() { return balance; }
    public void setBalance(Integer balance) { this.balance = balance; }
    public Enums.StockReason getReason() { return reason; }
    public void setReason(Enums.StockReason reason) { this.reason = reason; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public Instant getCreatedAt() { return createdAt; }
}
