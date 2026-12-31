package com.neerfin.backend.admin.config;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final String adminName;
    private final String adminMobile;

    public AdminBootstrap(
            UserRepository userRepository,
            @Value("${app.bootstrap-admin.name}") String adminName,
            @Value("${app.bootstrap-admin.mobile-number}") String adminMobile) {

        this.userRepository = userRepository;
        this.adminName = adminName;
        this.adminMobile = adminMobile;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (adminName == null || adminName.isBlank()) {
            throw new IllegalStateException("Admin name is required");
        }

        if (adminMobile == null ||
                !adminMobile.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalStateException(
                    "Admin mobile must use international format, e.g. +919876543210"
            );
        }

        var existingUser = userRepository.findByMobileNumber(adminMobile);

        if (existingUser.isPresent()) {
            if (existingUser.get().getRole() != UserRole.ADMIN) {
                throw new IllegalStateException(
                        "Configured admin mobile already belongs to a non-admin user"
                );
            }

            System.out.println("Initial admin already exists.");
            return;
        }

        if (userRepository.existsByRole(UserRole.ADMIN)) {
            throw new IllegalStateException(
                    "An admin already exists with a different mobile number"
            );
        }

        User admin = new User();
        admin.setName(adminName);
        admin.setMobileNumber(adminMobile);
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);

        userRepository.save(admin);

        System.out.println("Initial admin created successfully.");
    }
}