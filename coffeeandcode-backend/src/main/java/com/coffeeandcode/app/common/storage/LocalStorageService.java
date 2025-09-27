package com.coffeeandcode.app.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    @Value("${app.storage.local-root}")
    private String localRoot;

    @Value("${app.storage.public-base-url}")
    private String publicBaseUrl;

    @Override
    public StoredObject storeProductFile(Long productId, MultipartFile file) {
        try {
            String cleanName = StringUtils.cleanPath(file.getOriginalFilename()==null ? "file" : file.getOriginalFilename());
            String ext = "";
            int dot = cleanName.lastIndexOf('.');
            if (dot >= 0) ext = cleanName.substring(dot);
            String newName = UUID.randomUUID().toString().replace("-", "") + ext;

            Path dir = Path.of(localRoot, "products", String.valueOf(productId)).toAbsolutePath();
            Files.createDirectories(dir);
            Path dest = dir.resolve(newName);

            Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

            String url = publicBaseUrl + "/products/" + productId + "/" + newName;
            String mime = file.getContentType();
            long size = file.getSize();
            return new StoredObject(url, dest.toString(), newName, mime, size);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Override
    public boolean delete(String absolutePath) {
        try {
            if (absolutePath == null) return false;
            return Files.deleteIfExists(Path.of(absolutePath));
        } catch (IOException e) {
            return false;
        }
    }
}
