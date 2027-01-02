package com.neerfin.backend.customer.wishlist.dto;

import java.util.List;

public record WishlistIdsResponse(
        List<Long> productIds
) {
}
