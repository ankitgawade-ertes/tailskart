package com.tailskart.repository;

import com.tailskart.entity.Enums;
import com.tailskart.entity.PrescriptionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PrescriptionRequestRepository extends JpaRepository<PrescriptionRequest, String> {
    List<PrescriptionRequest> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    Optional<PrescriptionRequest> findByIdAndCustomerId(String id, String customerId);
    Page<PrescriptionRequest> findByStatusOrderByCreatedAtDesc(Enums.PrescriptionStatus status, Pageable pageable);
    Page<PrescriptionRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatusInAndCreatedAtAfter(List<Enums.PrescriptionStatus> statuses, Instant after);
}
