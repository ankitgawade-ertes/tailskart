package com.tailskart.repository;

import com.tailskart.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, String> {
    List<StockMovement> findByVariantIdOrderByCreatedAtDesc(String variantId);
}
