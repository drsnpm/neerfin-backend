package com.neerfin.backend.product.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class LocalProductImageStorage implements ProductImageStorage {

    private static final long MAX_IMAGE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final String PNG_SIGNATURE = "89504e470d0a1a0a";

    private final Path uploadDirectory;

    public LocalProductImageStorage(
            @Value("${app.upload.directory:uploads/product-images}")
            String uploadDirectory
    ) {
        this.uploadDirectory = Path.of(uploadDirectory)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public StoredProductImage store(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose an image to upload."
            );
        }

        if (image.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Product images cannot exceed 10 MB."
            );
        }

        byte[] content;
        try {
            content = image.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the uploaded image.",
                    exception
            );
        }

        String extension = getImageExtension(content);
        String fileName = UUID.randomUUID() + extension;
        Path target = uploadDirectory.resolve(fileName).normalize();

        if (!target.startsWith(uploadDirectory)) {
            throw new IllegalStateException("Invalid product image path.");
        }

        try {
            Files.createDirectories(uploadDirectory);
            Files.write(
                    target,
                    content,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to store the uploaded image.",
                    exception
            );
        }

        return new StoredProductImage(fileName);
    }

    @Override
    public Resource load(String fileName) {
        if (fileName == null
                || !fileName.matches(
                        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)"
                )) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product image not found."
            );
        }

        Path imagePath = uploadDirectory.resolve(fileName).normalize();
        if (!imagePath.startsWith(uploadDirectory)
                || !Files.isRegularFile(imagePath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product image not found."
            );
        }

        return new FileSystemResource(imagePath);
    }

    @Override
    public String getContentType(String fileName) {
        String lowerCaseFileName = fileName.toLowerCase(Locale.ROOT);
        if (lowerCaseFileName.endsWith(".png")) {
            return "image/png";
        }
        if (lowerCaseFileName.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    private String getImageExtension(byte[] content) {
        if (startsWith(content, HexFormat.of().parseHex(PNG_SIGNATURE))) {
            return ".png";
        }
        if (content.length >= 3
                && content[0] == (byte) 0xff
                && content[1] == (byte) 0xd8
                && content[2] == (byte) 0xff) {
            return ".jpg";
        }
        if (content.length >= 12
                && content[0] == 'R'
                && content[1] == 'I'
                && content[2] == 'F'
                && content[3] == 'F'
                && content[8] == 'W'
                && content[9] == 'E'
                && content[10] == 'B'
                && content[11] == 'P') {
            return ".webp";
        }

        throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Upload a JPEG, PNG, or WebP image."
        );
    }

    private boolean startsWith(byte[] content, byte[] signature) {
        if (content.length < signature.length) {
            return false;
        }

        for (int index = 0; index < signature.length; index++) {
            if (content[index] != signature[index]) {
                return false;
            }
        }

        return true;
    }
}
