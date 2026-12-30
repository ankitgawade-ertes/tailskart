package com.tailskart.engagement.repository;

import com.tailskart.engagement.domain.ContactMessage;
import com.tailskart.shared.domain.Enums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, String> {
    Page<ContactMessage> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatusAndCreatedAtAfter(Enums.MessageStatus status, java.time.Instant after);
}
