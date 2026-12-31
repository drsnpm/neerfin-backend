package com.neerfin.backend.cutting.repository;

import com.neerfin.backend.cutting.entity.CuttingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CuttingTypeRepository extends JpaRepository<CuttingType, Long>,
        JpaSpecificationExecutor<CuttingType> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}