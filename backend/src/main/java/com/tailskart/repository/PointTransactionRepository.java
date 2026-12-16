package com.tailskart.repository;

import com.tailskart.entity.Enums;
import com.tailskart.entity.PointTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, String> {
    Page<PointTransaction> findByCustomerIdOrderByCreatedAtDesc(String customerId, Pageable pageable);
    boolean existsByReasonAndOrderId(Enums.PointReason reason, String orderId);
    boolean existsByReasonAndReviewId(Enums.PointReason reason, String reviewId);
}
