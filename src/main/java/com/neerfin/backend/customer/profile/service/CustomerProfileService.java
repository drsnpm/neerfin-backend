
package com.neerfin.backend.customer.profile.service;

import com.neerfin.backend.customer.admin.dto.CustomerResponse;
import com.neerfin.backend.customer.mapper.CustomerMapper;
import com.neerfin.backend.customer.profile.dto.CustomerProfileUpdateRequest;

import com.neerfin.backend.exception.ResourceNotFoundException;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerProfileService {

    private final UserRepository userRepository;

    public CustomerProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==========================================
    // GET LOGGED-IN CUSTOMER PROFILE
    // ==========================================

    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(String mobileNumber) {

        User customer = findActiveCustomer(mobileNumber);

        return CustomerMapper.toResponse(customer);
    }

    // ==========================================
    // UPDATE LOGGED-IN CUSTOMER PROFILE
    // ==========================================

    @Transactional
    public CustomerResponse updateMyProfile(
            String mobileNumber,
            CustomerProfileUpdateRequest request
    ) {

        User customer = findActiveCustomer(mobileNumber);

        customer.setName(request.name().trim());

        User savedCustomer = userRepository.save(customer);

        return CustomerMapper.toResponse(savedCustomer);
    }

    // ==========================================
    // COMMON CUSTOMER LOOKUP
    // ==========================================

    private User findActiveCustomer(String mobileNumber) {

        User customer = userRepository
                .findByMobileNumber(mobileNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer account not found."
                        )
                );

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer access required."
            );
        }

        if (!customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer account is inactive."
            );
        }

        return customer;
    }
}
