package com.tailskart.catalog.repository;

import com.tailskart.catalog.domain.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, String> {
    List<StockMovement> findByVariantIdOrderByCreatedAtDesc(String variantId);
}
