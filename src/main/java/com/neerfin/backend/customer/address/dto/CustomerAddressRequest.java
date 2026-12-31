package com.neerfin.backend.customer.address.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CustomerAddressRequest(

        @NotBlank(message = "Full address is required.")
        @Size(max = 500, message = "Address cannot exceed 500 characters.")
        String fullAddress,

        @NotBlank(message = "City is required.")
        @Size(max = 100, message = "City cannot exceed 100 characters.")
        String city,

        @NotBlank(message = "PIN code is required.")
        @Pattern(
                regexp = "^[1-9][0-9]{5}$",
                message = "Enter a valid 6-digit Indian PIN code."
        )
        String postalCode,

        @NotBlank(message = "Receiver name is required.")
        @Size(max = 100, message = "Receiver name cannot exceed 100 characters.")
        String receiverName,

        @NotBlank(message = "Receiver mobile number is required.")
        @Pattern(
                regexp = "^(\\+91)?[6-9][0-9]{9}$",
                message = "Enter a valid Indian mobile number."
        )
        String receiverMobile,

        @DecimalMin(value = "-90.0", message = "Invalid latitude.")
        @DecimalMax(value = "90.0", message = "Invalid latitude.")
        @Digits(integer = 3, fraction = 7)
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Invalid longitude.")
        @DecimalMax(value = "180.0", message = "Invalid longitude.")
        @Digits(integer = 3, fraction = 7)
        BigDecimal longitude

) {
}