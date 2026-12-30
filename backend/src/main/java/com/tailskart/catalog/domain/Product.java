package com.tailskart.catalog.domain;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.util.IdUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Product", indexes = {
    @Index(name = "idx_product_status_pet", columnList = "status, pet"),
    @Index(name = "idx_product_category", columnList = "categoryId"),
    @Index(name = "idx_product_brand", columnList = "brand"),
    @Index(name = "idx_product_min_price", columnList = "minPrice")
})
public class Product {
    @Id
    private String id;

    @org.hibernate.annotations.Generated
    @Column(unique = true, insertable = false, updatable = false, columnDefinition = "serial")
    private Integer seq;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.Pet pet;

    @Column(nullable = false)
    private String categoryId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoryId", insertable = false, updatable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.ProductStatus status = Enums.ProductStatus.ACTIVE;

    @Column(columnDefinition = "text", nullable = false)
    private String description = "";

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private String[] highlights = new String[0];

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String specs = "[]";

    private String badge;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private String[] tags = new String[0];

    private String lifeStage;
    private String breedSize;
    private String diet;
    private String flavour;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String options = "[]";

    private String videoUrl;
    private String hsn;

    @Column(nullable = false)
    private Integer gstRate = 18;

    @Column(nullable = false)
    private String artKind = "bag";

    @Column(nullable = false)
    private String tint = "#f3ece1";

    @Column(nullable = false)
    private Double rating = 0.0;

    @Column(nullable = false)
    private Integer reviewCount = 0;

    @Column(nullable = false)
    private Integer minPrice = 0;

    @Column(nullable = false)
    private Integer maxDiscount = 0;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<Variant> variants = new ArrayList<>();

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
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public Enums.Pet getPet() { return pet; }
    public void setPet(Enums.Pet pet) { this.pet = pet; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public Category getCategory() { return category; }
    public Enums.ProductStatus getStatus() { return status; }
    public void setStatus(Enums.ProductStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String[] getHighlights() { return highlights; }
    public void setHighlights(String[] highlights) { this.highlights = highlights; }
    @com.fasterxml.jackson.annotation.JsonRawValue
    public String getSpecs() { return specs != null ? specs : "[]"; }
    public void setSpecs(String specs) { this.specs = specs; }
    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
    public String[] getTags() { return tags; }
    public void setTags(String[] tags) { this.tags = tags; }
    public String getLifeStage() { return lifeStage; }
    public void setLifeStage(String lifeStage) { this.lifeStage = lifeStage; }
    public String getBreedSize() { return breedSize; }
    public void setBreedSize(String breedSize) { this.breedSize = breedSize; }
    public String getDiet() { return diet; }
    public void setDiet(String diet) { this.diet = diet; }
    public String getFlavour() { return flavour; }
    public void setFlavour(String flavour) { this.flavour = flavour; }
    @com.fasterxml.jackson.annotation.JsonRawValue
    public String getOptions() { return options != null ? options : "[]"; }
    public void setOptions(String options) { this.options = options; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getHsn() { return hsn; }
    public void setHsn(String hsn) { this.hsn = hsn; }
    public Integer getGstRate() { return gstRate; }
    public void setGstRate(Integer gstRate) { this.gstRate = gstRate; }
    public String getArtKind() { return artKind; }
    public void setArtKind(String artKind) { this.artKind = artKind; }
    public String getTint() { return tint; }
    public void setTint(String tint) { this.tint = tint; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public Integer getMinPrice() { return minPrice; }
    public void setMinPrice(Integer minPrice) { this.minPrice = minPrice; }
    public Integer getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(Integer maxDiscount) { this.maxDiscount = maxDiscount; }
    public List<ProductImage> getImages() { return images; }
    public void setImages(List<ProductImage> images) { this.images = images; }
    public List<Variant> getVariants() { return variants; }
    public void setVariants(List<Variant> variants) { this.variants = variants; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
