package com.neerfin.backend.delivery.serviceability.repository;

import com.neerfin.backend.delivery.serviceability.entity.ServiceablePincode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface ServiceablePincodeRepository extends JpaRepository<ServiceablePincode, Long>,
        JpaSpecificationExecutor<ServiceablePincode> {

    boolean existsByPostalCode(String postalCode);

    boolean existsByPostalCodeAndIdNot(String postalCode, Long id);

    Optional<ServiceablePincode> findByPostalCode(String postalCode);
    Optional<ServiceablePincode> findByPostalCodeAndIsActiveTrue(String postalCode);
}
