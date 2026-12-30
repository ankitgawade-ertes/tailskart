package com.tailskart.catalog.domain;

import com.tailskart.shared.util.IdUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "Variant", indexes = {
    @Index(name = "idx_variant_product_sort", columnList = "productId, sortOrder"),
    @Index(name = "idx_variant_barcode", columnList = "barcode")
})
public class Variant {
    @Id
    private String id;

    @Column(nullable = false)
    private String productId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productId", insertable = false, updatable = false)
    private Product product;

    @Column(nullable = false)
    private String label;

    @Column(unique = true)
    private String sku;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer mrp;

    private Integer grams;

    @Column(nullable = false)
    private Integer stock = 0;

    private String barcode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String options = "{}";

    private String imageUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String images = "[]";

    @Column(nullable = false)
    private Integer lowStockAt = 5;

    private String location;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean isActive = true;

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
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public Product getProduct() { return product; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Integer getMrp() { return mrp; }
    public void setMrp(Integer mrp) { this.mrp = mrp; }
    public Integer getGrams() { return grams; }
    public void setGrams(Integer grams) { this.grams = grams; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    @com.fasterxml.jackson.annotation.JsonRawValue
    public String getImages() { return images != null ? images : "[]"; }
    public void setImages(String images) { this.images = images; }
    public Integer getLowStockAt() { return lowStockAt; }
    public void setLowStockAt(Integer lowStockAt) { this.lowStockAt = lowStockAt; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public boolean isInStock() { return Boolean.TRUE.equals(isActive) && stock != null && stock > 0; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
