package com.neerfin.backend.customer.address.repository;

import com.neerfin.backend.customer.address.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository
        extends JpaRepository<CustomerAddress, Long> {

    List<CustomerAddress>
    findAllByCustomerIdOrderByDefaultAddressDescCreatedAtDesc(Long customerId);

    Optional<CustomerAddress> findByIdAndCustomerId(
            Long id,
            Long customerId
    );

    boolean existsByCustomerId(Long customerId);
}