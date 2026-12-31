package com.neerfin.backend.customer.address.mapper;

import com.neerfin.backend.customer.address.dto.CustomerAddressResponse;
import com.neerfin.backend.customer.address.entity.CustomerAddress;

public final class CustomerAddressMapper {

    private CustomerAddressMapper() {
    }

    public static CustomerAddressResponse toResponse(CustomerAddress address) {

        return new CustomerAddressResponse(
                address.getId(),
                address.getFullAddress(),
                address.getCity(),
                address.getPostalCode(),
                address.getReceiverName(),
                address.getReceiverMobile(),
                address.getLatitude(),
                address.getLongitude(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}