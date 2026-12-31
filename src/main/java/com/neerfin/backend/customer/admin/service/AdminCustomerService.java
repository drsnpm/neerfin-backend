
package com.neerfin.backend.customer.admin.service;

import com.neerfin.backend.customer.admin.dto.*;
import com.neerfin.backend.customer.mapper.CustomerMapper;
import com.neerfin.backend.exception.ResourceAlreadyExistsException;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.neerfin.backend.customer.validation.IndianMobileNumber;

import java.util.Locale;

@Service
public class AdminCustomerService {

    private final UserRepository userRepository;

    public AdminCustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }



    private String normalizeMobile(String mobileNumber) {

        try {

            return IndianMobileNumber.normalize(mobileNumber);

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }

    // ==========================================
    // CREATE CUSTOMER
    // ==========================================



    @Transactional
    public CustomerCreateResponse createCustomer(
            CustomerCreateRequest request
    ) {

        String name = request.name().trim();

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        if (userRepository.existsByMobileNumber(mobileNumber)) {

            throw new ResourceAlreadyExistsException(
                    "Mobile number already exists."
            );
        }

        User customer = new User();

        customer.setName(name);
        customer.setMobileNumber(mobileNumber);
        customer.setRole(UserRole.CUSTOMER);
        customer.setActive(true);

        User savedCustomer = userRepository.save(customer);

        return new CustomerCreateResponse(
                true,
                "Customer created successfully.",
                CustomerMapper.toResponse(savedCustomer),
                savedCustomer.getCreatedAt()
        );
    }


    // ==========================================
    // GET CUSTOMER BY USER ID
    // ==========================================

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long userId) {

        User customer = findCustomer(userId);

        return CustomerMapper.toResponse(customer);
    }

    // ==========================================
    // GET ALL / SEARCH CUSTOMERS
    // ==========================================

    @Transactional(readOnly = true)
    public CustomerPageResponse getAllCustomers(
            String name,
            String mobileNumber,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative."
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100."
            );
        }

        name = toSearchPattern(name);
        mobileNumber = toSearchPattern(mobileNumber);

        String sortProperty = switch (
                sortBy == null || sortBy.isBlank()
                        ? "name"
                        : sortBy.trim()
                ) {
            case "name" -> "name";
            case "mobileNumber" -> "mobileNumber";
            case "createdAt" -> "createdAt";
            case "active" -> "active";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field."
            );
        };

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(
                    direction == null || direction.isBlank()
                            ? "asc"
                            : direction.trim()
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be ASC or DESC."
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortProperty)
        );

        Page<User> customerPage =
                userRepository.searchCustomers(
                        UserRole.CUSTOMER,
                        active,
                        name,
                        mobileNumber,
                        pageable
                );

        Page<CustomerResponse> responsePage =
                customerPage.map(CustomerMapper::toResponse);

        return new CustomerPageResponse(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages(),
                responsePage.isFirst(),
                responsePage.isLast()
        );
    }

    // ==========================================
    // UPDATE CUSTOMER
    // ==========================================



    @Transactional
    public CustomerResponse updateCustomer(
            Long userId,
            CustomerUpdateRequest request
    ) {

        User customer = findCustomer(userId);

        String name = request.name().trim();

        String mobileNumber = normalizeMobile(
                request.mobileNumber()
        );

        if (userRepository.existsByMobileNumberAndIdNot(
                mobileNumber,
                customer.getId()
        )) {

            throw new ResourceAlreadyExistsException(
                    "Mobile number already exists."
            );
        }

        customer.setName(name);
        customer.setMobileNumber(mobileNumber);

        User savedCustomer = userRepository.save(customer);

        return CustomerMapper.toResponse(savedCustomer);
    }

    // ==========================================
    // ACTIVATE / DEACTIVATE CUSTOMER
    // ==========================================

    @Transactional
    public CustomerResponse updateCustomerStatus(
            Long userId,
            CustomerStatusUpdateRequest request
    ) {

        User customer = findCustomer(userId);

        customer.setActive(request.active());

        User savedCustomer = userRepository.save(customer);

        return CustomerMapper.toResponse(savedCustomer);
    }

    // ==========================================
    // COMMON CUSTOMER LOOKUP
    // ==========================================

    private User findCustomer(Long userId) {

        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid customer user ID."
            );
        }

        User customer = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found."
                        )
                );

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new ResourceNotFoundException(
                    "Customer not found."
            );
        }

        return customer;
    }

    private String toSearchPattern(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return "%"
                + value.trim().toLowerCase(Locale.ROOT)
                + "%";
    }
}
