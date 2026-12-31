
package com.neerfin.backend.cutting.repository;

import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductCuttingOptionRepository
        extends JpaRepository<ProductCuttingOption, Long> {

    Optional<ProductCuttingOption> findByIdAndProduct_Id(
            Long id,
            Long productId
    );
}
