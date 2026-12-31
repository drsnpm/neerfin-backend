package com.neerfin.backend.admin.profile.service;

import com.neerfin.backend.admin.profile.dto.AdminProfileResponse;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminProfileService {

    private final UserRepository userRepository;

    public AdminProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==========================================
    // GET LOGGED-IN ADMIN PROFILE
    // ==========================================

    @Transactional(readOnly = true)
    public AdminProfileResponse getMyProfile(String mobileNumber) {

        User admin = userRepository
                .findByMobileNumber(mobileNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Admin account not found."
                        )
                );

        if (admin.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin access required."
            );
        }

        if (!admin.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin account is inactive."
            );
        }

        return new AdminProfileResponse(
                admin.getId(),
                admin.getName(),
                admin.getMobileNumber(),
                admin.getRole().name(),
                admin.isActive(),
                admin.getCreatedAt()
        );
    }
}