
package com.neerfin.backend.cutting.service;

import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.cutting.dto.*;
import com.neerfin.backend.cutting.entity.CuttingType;
import com.neerfin.backend.cutting.repository.CuttingTypeRepository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CuttingTypeService {

    private final CuttingTypeRepository repo;

    public CuttingTypeService(CuttingTypeRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public CuttingTypeResponse create(CuttingTypeRequest request) {
        String name = request.name().trim();

        if (repo.existsByNameIgnoreCase(name)) {
            throw conflict("Cutting type already exists: " + name);
        }

        CuttingType cuttingType = new CuttingType(name);

        if (request.isActive() != null) {
            cuttingType.setIsActive(request.isActive());
        }

        return map(repo.save(cuttingType));
    }

    public CuttingTypePageResponse getAll(
            Boolean activeOnly,
            String search,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "name")
        );

        Specification<CuttingType> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (Boolean.TRUE.equals(activeOnly)) {
                predicates.add(cb.isTrue(root.get("isActive")));
            }

            if (search != null && !search.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("name")),
                                "%" + search.trim().toLowerCase(Locale.ROOT) + "%"
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<CuttingTypeResponse> result = repo.findAll(specification, pageable)
                .map(this::map);

        return CuttingTypePageResponse.from(result);
    }

    public CuttingTypeResponse getById(Long id) {
        return map(find(id));
    }

    @Transactional
    public CuttingTypeResponse update(Long id, CuttingTypeRequest request) {
        CuttingType cuttingType = find(id);
        String name = request.name().trim();

        if (repo.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw conflict("Cutting type already exists: " + name);
        }

        cuttingType.setName(name);

        if (request.isActive() != null) {
            cuttingType.setIsActive(request.isActive());
        }

        return map(cuttingType);
    }

    @Transactional
    public CuttingTypeResponse updateStatus(
            Long id,
            CuttingTypeStatusRequest request
    ) {
        CuttingType cuttingType = find(id);
        cuttingType.setIsActive(request.isActive());

        return map(cuttingType);
    }

    @Transactional
    public void delete(Long id) {
        CuttingType cuttingType = find(id);

        try {
            repo.delete(cuttingType);
            repo.flush();
        } catch (DataIntegrityViolationException ex) {
            throw conflict(
                    "Cannot delete this cutting type because it is being used by other records."
            );
        }
    }

    private CuttingType find(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cutting type not found: " + id
                        )
                );
    }

    private CuttingTypeResponse map(CuttingType cuttingType) {
        return new CuttingTypeResponse(
                cuttingType.getId(),
                cuttingType.getName(),
                cuttingType.getIsActive(),
                cuttingType.getCreatedAt(),
                cuttingType.getUpdatedAt()
        );
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message
        );
    }
}
