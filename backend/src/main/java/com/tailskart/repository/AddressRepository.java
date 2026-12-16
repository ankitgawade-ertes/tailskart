package com.tailskart.repository;

import com.tailskart.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, String> {
    List<Address> findByCustomerIdOrderByIsDefaultDescCreatedAtDesc(String customerId);
    Optional<Address> findByIdAndCustomerId(String id, String customerId);
}
