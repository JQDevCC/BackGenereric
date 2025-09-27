package com.coffeeandcode.app.features.products.web;

import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.domain.ProductStatus;
import com.coffeeandcode.app.features.products.repo.ProductMediaRepository;
import com.coffeeandcode.app.features.products.repo.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public/products")
public class PublicProductsController {

    private final ProductRepository products;
    private final ProductMediaRepository mediaRepo;

    public PublicProductsController(ProductRepository products, ProductMediaRepository mediaRepo) {
        this.products = products; this.mediaRepo = mediaRepo;
    }

    @GetMapping
    public Page<ProductDto> list(@RequestParam(required = false) String q, Pageable pageable) {
        String query = (q==null ? "" : q);
        var page = products.findByStatusAndEnabledAndNameContainingIgnoreCaseOrStatusAndEnabledAndSkuContainingIgnoreCase(
                ProductStatus.PUBLISHED, true, query,
                ProductStatus.PUBLISHED, true, query, pageable);
        return page.map(this::map);
    }

    @GetMapping("/{slug}")
    public ProductDetailDto get(@PathVariable String slug) {
        var p = products.findBySlugAndStatusAndEnabled(slug, ProductStatus.PUBLISHED, true)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Product not found"));

        var media = mediaRepo.findByProductOrderBySortOrderAscIdAsc(p).stream()
                .map(m -> new MediaDto(m.getId(), m.getType(), m.getUrl(), m.getAltText(), m.getPrimary(), m.getSortOrder()))
                .toList();

        return new ProductDetailDto(
                p.getId(), p.getName(), p.getSlug(), p.getDescription(), p.getPrice(),
                p.getCurrency(), media, p.getMetaTitle(), p.getMetaDescription()
        );
    }

    // --- DTOs públicos minimalistas ---
    record ProductDto(Long id, String name, String slug, String coverUrl, java.math.BigDecimal price, String currency) {}
    record MediaDto(Long id, String type, String url, String altText, Boolean primary, Integer sortOrder) {}
    record ProductDetailDto(Long id, String name, String slug, String description,
                            java.math.BigDecimal price, String currency,
                            java.util.List<MediaDto> media,
                            String metaTitle, String metaDescription) {}

    private ProductDto map(Product p) {
        // Buscar portada si existe (por performance real usarías un JOIN optimizado/consulta específica)
        var media = mediaRepo.findByProductOrderBySortOrderAscIdAsc(p);
        String cover = media.stream().filter(m -> Boolean.TRUE.equals(m.getPrimary())).map(m -> m.getUrl())
                .findFirst().orElseGet(() -> media.stream().findFirst().map(m -> m.getUrl()).orElse(null));
        return new ProductDto(p.getId(), p.getName(), p.getSlug(), cover, p.getPrice(), p.getCurrency());
    }
}
