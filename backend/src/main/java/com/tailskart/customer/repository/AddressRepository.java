package com.tailskart.customer.repository;

import com.tailskart.customer.domain.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, String> {
    List<Address> findByCustomerIdOrderByIsDefaultDescCreatedAtDesc(String customerId);
    Optional<Address> findByIdAndCustomerId(String id, String customerId);
}
