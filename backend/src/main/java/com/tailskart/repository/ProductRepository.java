package com.tailskart.repository;

import com.tailskart.entity.Enums;
import com.tailskart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);
    List<Product> findByStatusOrderByCreatedAtDesc(Enums.ProductStatus status);
    boolean existsBySlug(String slug);
}
