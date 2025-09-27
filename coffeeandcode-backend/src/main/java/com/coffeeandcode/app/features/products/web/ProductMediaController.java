package com.coffeeandcode.app.features.products.web;

import com.coffeeandcode.app.features.products.domain.ProductMedia;
import com.coffeeandcode.app.features.products.service.ProductMediaService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/media")
public class ProductMediaController {
    private final ProductMediaService service;
    public ProductMediaController(ProductMediaService service){ this.service = service; }

    // Subir IMAGEN (multipart)
    @PostMapping(consumes = {"multipart/form-data"})
    public ProductMedia uploadImage(
            @PathVariable Long productId,
            @RequestPart("file") MultipartFile file,
            @RequestPart(value="altText", required=false) String altText) {
        return service.uploadImage(productId, file, altText);
    }

    // Agregar VIDEO externo (YouTube/Vimeo)
    record ExternalVideoReq(@NotBlank String url, String altText, Integer durationSec) {}
    @PostMapping("/external-video")
    public ProductMedia addExternalVideo(@PathVariable Long productId, @RequestBody ExternalVideoReq req) {
        return service.addExternalVideo(productId, req.url(), req.altText(), req.durationSec());
    }

    @GetMapping
    public List<ProductMedia> list(@PathVariable Long productId) {
        return service.list(productId);
    }

    @PutMapping("/{mediaId}/primary")
    public void setPrimary(@PathVariable Long productId, @PathVariable Long mediaId) {
        service.setPrimary(productId, mediaId);
    }

    record ReorderReq(List<Long> ids) {}
    @PutMapping("/reorder")
    public void reorder(@PathVariable Long productId, @RequestBody ReorderReq req) {
        service.reorder(productId, req.ids());
    }

    record AltReq(String altText) {}
    @PutMapping("/{mediaId}")
    public void updateAlt(@PathVariable Long productId, @PathVariable Long mediaId, @RequestBody AltReq req) {
        service.updateAlt(productId, mediaId, req.altText());
    }

    @DeleteMapping("/{mediaId}")
    public void delete(@PathVariable Long productId, @PathVariable Long mediaId) {
        service.delete(productId, mediaId);
    }
}
