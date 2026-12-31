package com.neerfin.backend.cutting.service;

import com.neerfin.backend.cutting.dto.CuttingTypePageResponse;
import com.neerfin.backend.cutting.entity.CuttingType;
import com.neerfin.backend.cutting.repository.CuttingTypeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CuttingTypeServiceTest {
    private final CuttingTypeRepository repository = mock(CuttingTypeRepository.class);
    private final CuttingTypeService service = new CuttingTypeService(repository);

    @Test
    void getAllReturnsRequestedPageAndPaginationMetadata() {
        Pageable pageable = PageRequest.of(1, 10, Sort.by(Sort.Direction.ASC, "name"));
        CuttingType cuttingType = new CuttingType("Fillet");
        when(repository.findAll(
                org.mockito.ArgumentMatchers.<Specification<CuttingType>>any(),
                eq(pageable)
        )).thenReturn(new PageImpl<>(
                List.of(cuttingType, new CuttingType("Steaks")),
                pageable,
                12
        ));

        CuttingTypePageResponse result = service.getAll(null, "fil", 1, 10);

        assertEquals(1, result.page());
        assertEquals(10, result.size());
        assertEquals(12, result.totalElements());
        assertEquals(2, result.totalPages());
        assertTrue(result.last());
        assertEquals("Fillet", result.cuttingTypes().get(0).name());
        verify(repository).findAll(
                org.mockito.ArgumentMatchers.<Specification<CuttingType>>any(),
                eq(pageable)
        );
    }
}
