package com.tailskart.catalog.repository;

import com.tailskart.catalog.domain.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VariantRepository extends JpaRepository<Variant, String> {
    Optional<Variant> findBySku(String sku);
    List<Variant> findByProductIdOrderBySortOrderAsc(String productId);
    List<Variant> findByIdIn(List<String> ids);
}
