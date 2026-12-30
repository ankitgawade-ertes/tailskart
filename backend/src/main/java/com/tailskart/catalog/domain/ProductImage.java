package com.tailskart.catalog.domain;

import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;

@Entity
@Table(name = "ProductImage", indexes = {
    @Index(name = "idx_product_image_sort", columnList = "productId, sortOrder")
})
public class ProductImage {
    @Id
    private String id;

    @Column(nullable = false)
    private String productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productId", insertable = false, updatable = false)
    private Product product;

    @Column(nullable = false)
    private String url;

    private String key;

    @Column(nullable = false)
    private String alt = "";

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
