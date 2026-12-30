package com.tailskart.order.repository;

import com.tailskart.order.domain.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, String> {
    Optional<Coupon> findByCodeIgnoreCase(String code);
    List<Coupon> findByIsActiveTrueAndIsPublicTrueOrderByCreatedAtDesc();
    List<Coupon> findAllByOrderByCreatedAtDesc();
}
