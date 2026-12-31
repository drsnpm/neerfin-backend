
package com.neerfin.backend.customer.mapper;

import com.neerfin.backend.customer.admin.dto.CustomerResponse;
import com.neerfin.backend.user.entity.User;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerResponse toResponse(User user) {

        return new CustomerResponse(
                user.getId(),
                user.getName(),
                user.getMobileNumber(),
                user.getRole().name(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
