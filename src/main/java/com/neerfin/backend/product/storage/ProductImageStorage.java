package com.neerfin.backend.product.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ProductImageStorage {

    StoredProductImage store(MultipartFile image);

    Resource load(String fileName);

    String getContentType(String fileName);

    record StoredProductImage(String fileName) {
    }
}
