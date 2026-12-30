package com.tailskart.order.domain;

import com.tailskart.shared.util.IdUtil;
import jakarta.persistence.*;

@Entity
@Table(name = "OrderItem", indexes = {
    @Index(name = "idx_order_item_order", columnList = "orderId")
})
public class OrderItem {
    @Id
    private String id;

    @Column(nullable = false)
    private String orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orderId", insertable = false, updatable = false)
    private Order order;

    private String productId;
    private String variantId;

    @Column(nullable = false)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String variantLabel;

    private String sku;
    private String image;

    @Column(nullable = false)
    private String artKind = "bag";

    @Column(nullable = false)
    private String tint = "#f3ece1";

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer mrp;

    @Column(nullable = false)
    private Integer qty;

    private String hsn;

    @Column(nullable = false)
    private Integer gstRate = 18;

    @PrePersist
    void prePersist() {
        if (id == null) id = IdUtil.newId();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getVariantId() { return variantId; }
    public void setVariantId(String variantId) { this.variantId = variantId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getVariantLabel() { return variantLabel; }
    public void setVariantLabel(String variantLabel) { this.variantLabel = variantLabel; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getArtKind() { return artKind; }
    public void setArtKind(String artKind) { this.artKind = artKind; }
    public String getTint() { return tint; }
    public void setTint(String tint) { this.tint = tint; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Integer getMrp() { return mrp; }
    public void setMrp(Integer mrp) { this.mrp = mrp; }
    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }
    public String getHsn() { return hsn; }
    public void setHsn(String hsn) { this.hsn = hsn; }
    public Integer getGstRate() { return gstRate; }
    public void setGstRate(Integer gstRate) { this.gstRate = gstRate; }
}
