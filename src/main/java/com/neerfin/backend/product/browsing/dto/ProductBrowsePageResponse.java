
package com.neerfin.backend.product.browsing.dto;

import java.util.List;

public record ProductBrowsePageResponse(

        List<ProductBrowseResponse> products,

        int page,

        int size,

        long totalElements,

        int totalPages,

        boolean first,

        boolean last

) {
}
