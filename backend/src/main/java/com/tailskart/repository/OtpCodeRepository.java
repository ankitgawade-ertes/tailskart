package com.tailskart.repository;

import com.tailskart.entity.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, String> {
    long countByPhoneAndCreatedAtAfter(String phone, Instant after);
    Optional<OtpCode> findFirstByPhoneAndConsumedAtIsNullOrderByCreatedAtDesc(String phone);
}
