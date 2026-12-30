package com.tailskart.customer.repository;

import com.tailskart.customer.domain.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, WishlistItem.WishlistItemId> {
    List<WishlistItem> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    void deleteByCustomerIdAndProductId(String customerId, String productId);
}
