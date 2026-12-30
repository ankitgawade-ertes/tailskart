package com.tailskart.customer.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "WishlistItem")
@IdClass(WishlistItem.WishlistItemId.class)
public class WishlistItem {
    @Id
    private String customerId;

    @Id
    private String productId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public Instant getCreatedAt() { return createdAt; }

    public static class WishlistItemId implements Serializable {
        private String customerId;
        private String productId;

        public WishlistItemId() {}
        public WishlistItemId(String customerId, String productId) {
            this.customerId = customerId;
            this.productId = productId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof WishlistItemId that)) return false;
            return Objects.equals(customerId, that.customerId) && Objects.equals(productId, that.productId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(customerId, productId);
        }
    }
}
