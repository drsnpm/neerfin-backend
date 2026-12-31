package com.neerfin.backend.delivery.serviceability.service;

import com.neerfin.backend.delivery.serviceability.dto.*;
import com.neerfin.backend.delivery.serviceability.entity.ServiceablePincode;
import com.neerfin.backend.delivery.serviceability.repository.ServiceablePincodeRepository;
import com.neerfin.backend.exception.ResourceAlreadyExistsException;
import com.neerfin.backend.exception.ResourceNotFoundException;
import jakarta.persistence.criteria.Predicate;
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
import java.util.Optional;

@Service
public class DeliveryServiceabilityService {

    private final ServiceablePincodeRepository repository;

    public DeliveryServiceabilityService(ServiceablePincodeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PincodeResponse create(PincodeCreateRequest request) {
        String postalCode = normalizePostalCode(request.getPostalCode());
        if (repository.existsByPostalCode(postalCode)) {
            throw new ResourceAlreadyExistsException(
                    "A delivery PIN code already exists: " + postalCode
            );
        }

        ServiceablePincode pincode = new ServiceablePincode(
                postalCode,
                normalizeText(request.getAreaName()),
                normalizeText(request.getCity()),
                normalizeText(request.getDistrict()),
                normalizeText(request.getState())
        );
        return PincodeResponse.from(repository.save(pincode));
    }

    @Transactional(readOnly = true)
    public PincodeResponse getById(Long id) {
        return PincodeResponse.from(findById(id));
    }

    @Transactional(readOnly = true)
    public PincodePageResponse getAll(String search, Boolean activeOnly, int page, int size) {
        String normalizedSearch = normalizeSearch(search);
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "postalCode")
        );

        Specification<ServiceablePincode> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (normalizedSearch != null) {
                String pattern = "%" + normalizedSearch.toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("postalCode")), pattern),
                        cb.like(cb.lower(root.get("areaName")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern),
                        cb.like(cb.lower(root.get("district")), pattern),
                        cb.like(cb.lower(root.get("state")), pattern)
                ));
            }

            if (activeOnly != null) {
                predicates.add(cb.equal(root.get("isActive"), activeOnly));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<PincodeResponse> result = repository.findAll(specification, pageable)
                .map(PincodeResponse::from);
        return PincodePageResponse.from(result);
    }

    @Transactional
    public PincodeResponse update(Long id, PincodeUpdateRequest request) {
        ServiceablePincode pincode = findById(id);
        String postalCode = normalizePostalCode(request.getPostalCode());

        if (repository.existsByPostalCodeAndIdNot(postalCode, id)) {
            throw new ResourceAlreadyExistsException(
                    "A delivery PIN code already exists: " + postalCode
            );
        }

        pincode.setPostalCode(postalCode);
        pincode.setAreaName(normalizeText(request.getAreaName()));
        pincode.setCity(normalizeText(request.getCity()));
        pincode.setDistrict(normalizeText(request.getDistrict()));
        pincode.setState(normalizeText(request.getState()));

        return PincodeResponse.from(repository.save(pincode));
    }

    @Transactional
    public PincodeResponse updateStatus(Long id, PincodeStatusRequest request) {
        ServiceablePincode pincode = findById(id);
        pincode.setIsActive(request.getIsActive());
        return PincodeResponse.from(repository.save(pincode));
    }

    @Transactional(readOnly = true)
    public DeliveryCheckResponse checkDelivery(String rawPostalCode) {
        if (rawPostalCode == null || !rawPostalCode.trim().matches("^[1-9][0-9]{5}$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid six-digit Indian PIN code."
            );
        }

        String postalCode = rawPostalCode.trim();
        Optional<ServiceablePincode> result = repository.findByPostalCodeAndIsActiveTrue(postalCode);

        if (result.isEmpty()) {
            return new DeliveryCheckResponse(
                    postalCode,
                    false,
                    "Sorry, delivery is not available at this location.",
                    null, null, null, null
            );
        }

        ServiceablePincode pincode = result.get();
        return new DeliveryCheckResponse(
                postalCode,
                true,
                "Good news! Delivery is available at this PIN code.",
                pincode.getAreaName(),
                pincode.getCity(),
                pincode.getDistrict(),
                pincode.getState()
        );
    }

    private ServiceablePincode findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Delivery PIN code not found with ID: " + id)
        );
    }

    private String normalizePostalCode(String postalCode) {
        return postalCode.trim();
    }

    private String normalizeText(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }

    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }
}
