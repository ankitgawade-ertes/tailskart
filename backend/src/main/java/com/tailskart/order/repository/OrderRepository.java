package com.tailskart.order.repository;

import com.tailskart.order.domain.Order;
import com.tailskart.shared.domain.Enums;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    Optional<Order> findByIdAndCustomerId(String id, String customerId);
    Optional<Order> findBySeqAndCustomerId(Integer seq, String customerId);
    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);
    Page<Order> findByCustomerIdOrderByCreatedAtDesc(String customerId, Pageable pageable);
    long countByCustomerIdAndStatusNot(String customerId, Enums.OrderStatus status);
    long countByCustomerIdAndCouponCodeAndStatusNot(String customerId, String couponCode, Enums.OrderStatus status);
    List<Order> findByStatusAndCreatedAtBefore(Enums.OrderStatus status, Instant before);
    long countByStatusInAndCreatedAtAfter(List<Enums.OrderStatus> statuses, Instant after);
}
