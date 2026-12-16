package com.tailskart.repository;

import com.tailskart.entity.Enums;
import com.tailskart.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {
    Page<Review> findByProductIdAndStatusOrderByCreatedAtDesc(String productId, Enums.ReviewStatus status, Pageable pageable);
    List<Review> findByProductIdAndStatus(String productId, Enums.ReviewStatus status);
    Optional<Review> findByProductIdAndCustomerId(String productId, String customerId);
    Page<Review> findByStatusOrderByCreatedAtDesc(Enums.ReviewStatus status, Pageable pageable);
    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatusAndCreatedAtAfter(Enums.ReviewStatus status, java.time.Instant after);
}
