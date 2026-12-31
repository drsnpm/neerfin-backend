package com.neerfin.backend.product.controller;

import com.neerfin.backend.product.storage.ProductImageStorage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/product-images")
@PreAuthorize("hasRole('ADMIN')")
public class ProductImageUploadController {

    private final ProductImageStorage imageStorage;
    private final String publicBaseUrl;

    public ProductImageUploadController(
            ProductImageStorage imageStorage,
            @Value("${app.upload.public-base-url:http://localhost:8080}")
            String publicBaseUrl
    ) {
        this.imageStorage = imageStorage;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageUploadResponse> upload(
            @RequestPart("file") MultipartFile file
    ) {
        ProductImageStorage.StoredProductImage storedImage =
                imageStorage.store(file);

        String imageUrl = publicBaseUrl
                + "/api/product-images/"
                + storedImage.fileName();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ProductImageUploadResponse(imageUrl));
    }

    public record ProductImageUploadResponse(String imageUrl) {
    }
}
