package com.tailskart.catalog.repository;

import com.tailskart.catalog.domain.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, String> {
    List<ProductImage> findByProductIdOrderBySortOrderAsc(String productId);
    void deleteByProductId(String productId);
}
