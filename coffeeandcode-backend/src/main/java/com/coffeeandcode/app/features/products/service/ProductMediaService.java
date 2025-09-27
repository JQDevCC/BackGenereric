package com.coffeeandcode.app.features.products.service;

import com.coffeeandcode.app.common.storage.StorageService;
import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.domain.ProductMedia;
import com.coffeeandcode.app.features.products.repo.ProductMediaRepository;
import com.coffeeandcode.app.features.products.repo.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductMediaService {
    private final ProductRepository products;
    private final ProductMediaRepository mediaRepo;
    private final StorageService storage;

    public ProductMediaService(ProductRepository products, ProductMediaRepository mediaRepo, StorageService storage) {
        this.products = products; this.mediaRepo = mediaRepo; this.storage = storage;
    }

    private Product getProductOr404(Long productId) {
        return products.findById(productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    public ProductMedia uploadImage(Long productId, MultipartFile file, String altText) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required");
        if (file.getContentType() == null || !file.getContentType().toLowerCase().startsWith("image/"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image/* allowed");

        var product = getProductOr404(productId);
        var stored = storage.storeProductFile(productId, file);

        var pm = new ProductMedia();
        pm.setProduct(product);
        pm.setType("IMAGE");
        pm.setStorageProvider("LOCAL");
        pm.setUrl(stored.url());
        pm.setFilename(stored.filename());
        pm.setMimeType(stored.mimeType());
        pm.setSizeBytes(stored.sizeBytes());
        pm.setAltText(altText);
        // sort: al final
        int sort = (int) mediaRepo.countByProduct(product);
        pm.setSortOrder(sort);
        // primera imagen -> primary
        if (sort == 0) pm.setPrimary(true);

        return mediaRepo.save(pm);
    }

    public ProductMedia addExternalVideo(Long productId, String url, String altText, Integer durationSec) {
        if (url == null || url.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "url is required");

        var product = getProductOr404(productId);
        var pm = new ProductMedia();
        pm.setProduct(product);
        pm.setType("VIDEO");
        pm.setStorageProvider("EXTERNAL");
        pm.setUrl(url.trim());
        pm.setAltText(altText);
        pm.setDurationSec(durationSec);
        int sort = (int) mediaRepo.countByProduct(product);
        pm.setSortOrder(sort);
        return mediaRepo.save(pm);
    }

    public List<ProductMedia> list(Long productId) {
        var product = getProductOr404(productId);
        return mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
    }

    public void setPrimary(Long productId, Long mediaId) {
        var product = getProductOr404(productId);
        var items = mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
        boolean found = false;
        for (var m : items) {
            boolean isTarget = m.getId().equals(mediaId);
            m.setPrimary(isTarget);
            if (isTarget) found = true;
        }
        if (!found) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "media not found");
        mediaRepo.saveAll(items);
    }

    public void reorder(Long productId, List<Long> mediaIdsInOrder) {
        var product = getProductOr404(productId);
        var items = mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
        if (mediaIdsInOrder.size() != items.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ids size mismatch");

        var byId = items.stream().collect(java.util.stream.Collectors.toMap(ProductMedia::getId, x->x));
        for (int i=0; i<mediaIdsInOrder.size(); i++) {
            var id = mediaIdsInOrder.get(i);
            var m = byId.get(id);
            if (m == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id not in product: " + id);
            m.setSortOrder(i);
        }
        mediaRepo.saveAll(items);
    }

    public void updateAlt(Long productId, Long mediaId, String altText) {
        var product = getProductOr404(productId);
        var items = mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
        var m = items.stream().filter(x -> x.getId().equals(mediaId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "media not found"));
        m.setAltText(altText);
        mediaRepo.save(m);
    }

    public void delete(Long productId, Long mediaId) {
        var product = getProductOr404(productId);
        var items = mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
        var m = items.stream().filter(x -> x.getId().equals(mediaId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "media not found"));

        // si es LOCAL intentamos borrar el archivo
        if ("LOCAL".equalsIgnoreCase(m.getStorageProvider())) {
            // la ruta absoluta no la guardamos en DB; como fallback, basta con borrar el registro;
            // si querés guardar absoluto: añadí un campo 'absolute_path' y usá storage.delete(abs).
        }
        mediaRepo.delete(m);

        // Reordenar sort_order y asegurar primary válido
        var remaining = mediaRepo.findByProductOrderBySortOrderAscIdAsc(product);
        for (int i=0; i<remaining.size(); i++) remaining.get(i).setSortOrder(i);
        // Si no hay primary, poner primary a la primera imagen si existe
        if (remaining.stream().noneMatch(ProductMedia::getPrimary)) {
            remaining.stream().filter(x -> "IMAGE".equalsIgnoreCase(x.getType())).findFirst()
                    .ifPresent(img -> img.setPrimary(true));
        }
        mediaRepo.saveAll(remaining);
    }
}
