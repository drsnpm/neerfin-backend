
package com.neerfin.backend.customer.admin.dto;

import java.util.List;

public record CustomerPageResponse(

        List<CustomerResponse> customers,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last

) {
}
