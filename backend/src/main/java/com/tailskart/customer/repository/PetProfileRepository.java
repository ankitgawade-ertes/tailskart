package com.tailskart.customer.repository;

import com.tailskart.customer.domain.PetProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PetProfileRepository extends JpaRepository<PetProfile, String> {
    List<PetProfile> findByCustomerIdOrderByCreatedAtAsc(String customerId);
    Optional<PetProfile> findByIdAndCustomerId(String id, String customerId);
}
