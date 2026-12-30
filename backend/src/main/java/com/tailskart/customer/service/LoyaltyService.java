package com.tailskart.customer.service;

import com.tailskart.customer.domain.Customer;
import com.tailskart.customer.domain.PointTransaction;
import com.tailskart.customer.repository.CustomerRepository;
import com.tailskart.customer.repository.PointTransactionRepository;
import com.tailskart.shared.domain.Enums;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltyService {
    private final CustomerRepository customerRepo;
    private final PointTransactionRepository pointRepo;

    public LoyaltyService(CustomerRepository customerRepo, PointTransactionRepository pointRepo) {
        this.customerRepo = customerRepo;
        this.pointRepo = pointRepo;
    }

    @Transactional
    public void awardPoints(String customerId, int points, Enums.PointReason reason, String note, String orderId, String reviewId, String actor) {
        if (points <= 0) return;
        if (orderId != null && pointRepo.existsByReasonAndOrderId(reason, orderId)) return;
        if (reviewId != null && pointRepo.existsByReasonAndReviewId(reason, reviewId)) return;

        Customer c = customerRepo.findById(customerId).orElse(null);
        if (c == null) return;

        c.setPoints(c.getPoints() + points);
        c.setLifetimePoints(c.getLifetimePoints() + points);
        customerRepo.save(c);

        PointTransaction tx = new PointTransaction();
        tx.setCustomerId(customerId);
        tx.setPoints(points);
        tx.setReason(reason);
        tx.setNote(note);
        tx.setOrderId(orderId);
        tx.setReviewId(reviewId);
        tx.setActor(actor);
        pointRepo.save(tx);
    }

    @Transactional
    public void deductPoints(String customerId, int points, Enums.PointReason reason, String note, String orderId, String actor) {
        if (points <= 0) return;
        Customer c = customerRepo.findById(customerId).orElse(null);
        if (c == null) return;

        int next = Math.max(0, c.getPoints() - points);
        c.setPoints(next);
        customerRepo.save(c);

        PointTransaction tx = new PointTransaction();
        tx.setCustomerId(customerId);
        tx.setPoints(-points);
        tx.setReason(reason);
        tx.setNote(note);
        tx.setOrderId(orderId);
        tx.setActor(actor);
        pointRepo.save(tx);
    }
}
