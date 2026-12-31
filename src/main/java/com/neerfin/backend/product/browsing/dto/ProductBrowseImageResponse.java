
package com.neerfin.backend.product.browsing.dto;

public record ProductBrowseImageResponse(

        Long id,

        String imageUrl,

        Boolean isPrimary,

        Integer displayOrder

) {
}
