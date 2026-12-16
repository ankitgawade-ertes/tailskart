package com.tailskart.repository;

import com.tailskart.entity.ContactMessage;
import com.tailskart.entity.Enums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, String> {
    Page<ContactMessage> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatusAndCreatedAtAfter(Enums.MessageStatus status, java.time.Instant after);
}
