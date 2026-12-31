package com.neerfin.backend.customer.address.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerAddressResponse(

        Long id,

        String fullAddress,
        String city,
        String postalCode,

        String receiverName,
        String receiverMobile,

        BigDecimal latitude,
        BigDecimal longitude,

        boolean defaultAddress,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}