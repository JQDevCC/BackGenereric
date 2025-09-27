package com.coffeeandcode.app.common.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    StoredObject storeProductFile(Long productId, MultipartFile file);
    boolean delete(String absolutePath);

    record StoredObject(String url, String absolutePath, String filename, String mimeType, long sizeBytes) {}
}