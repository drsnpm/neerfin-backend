package com.neerfin.backend.product.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalProductImageStorageTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void storesPngAndLoadsItByGeneratedFileName() throws Exception {
        LocalProductImageStorage storage =
                new LocalProductImageStorage(temporaryDirectory.toString());
        MockMultipartFile image = new MockMultipartFile(
                "file",
                "product.png",
                "image/png",
                new byte[]{
                        (byte) 0x89, 'P', 'N', 'G',
                        0x0d, 0x0a, 0x1a, 0x0a, 0x01
                }
        );

        ProductImageStorage.StoredProductImage storedImage =
                storage.store(image);

        assertTrue(storedImage.fileName().endsWith(".png"));
        assertTrue(storage.load(storedImage.fileName()).exists());
        assertEquals("image/png", storage.getContentType(storedImage.fileName()));
    }

    @Test
    void rejectsUnsupportedContentAndInvalidFileNames() {
        LocalProductImageStorage storage =
                new LocalProductImageStorage(temporaryDirectory.toString());
        MockMultipartFile image = new MockMultipartFile(
                "file",
                "not-an-image.jpg",
                "image/jpeg",
                "not an image".getBytes()
        );

        assertThrows(ResponseStatusException.class, () -> storage.store(image));
        assertThrows(
                ResponseStatusException.class,
                () -> storage.load("..\\outside.jpg")
        );
    }
}
