package com.tailskart.repository;

import com.tailskart.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, WishlistItem.WishlistItemId> {
    List<WishlistItem> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    void deleteByCustomerIdAndProductId(String customerId, String productId);
}
