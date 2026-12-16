package com.tailskart.repository;

import com.tailskart.entity.AppointmentRequest;
import com.tailskart.entity.Enums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface AppointmentRequestRepository extends JpaRepository<AppointmentRequest, String> {
    List<AppointmentRequest> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    Page<AppointmentRequest> findByStatusOrderByCreatedAtDesc(Enums.AppointmentStatus status, Pageable pageable);
    Page<AppointmentRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatusAndCreatedAtAfter(Enums.AppointmentStatus status, Instant after);
}
