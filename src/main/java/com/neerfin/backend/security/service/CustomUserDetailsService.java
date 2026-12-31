package com.neerfin.backend.security.service;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String mobileNumber)
            throws UsernameNotFoundException {

        // Find user using mobile number

        User user = userRepository
                .findByMobileNumber(mobileNumber)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found."
                        )
                );

        // Create Spring Security user

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getMobileNumber())
                .password("")
                .authorities("ROLE_" + user.getRole().name())
                .disabled(!user.isActive())
                .build();
    }
}