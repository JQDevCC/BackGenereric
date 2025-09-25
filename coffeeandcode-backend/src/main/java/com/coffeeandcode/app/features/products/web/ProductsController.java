package com.coffeeandcode.app.features.products.web;

import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.repo.ProductRepository;
import com.coffeeandcode.app.features.products.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductsController {

    private final ProductRepository repo;
    private final ProductService service;

    public ProductsController(ProductRepository repo, ProductService service) {
        this.repo = repo; this.service = service;
    }

    // GET /api/products?page=&size=&sort=&q=
    @GetMapping
    public Page<ProductDtos.ProductResponse> list(@RequestParam(required=false) String q, Pageable pageable) {
        var page = (q==null || q.isBlank())
                ? repo.findAll(pageable)
                : repo.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(q, q, pageable);
        return page.map(this::map);
    }

    @GetMapping("/{id}")
    public ProductDtos.ProductResponse get(@PathVariable Long id) {
        var p = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return map(p);
    }

    @PostMapping
    public ProductDtos.ProductResponse create(@RequestBody @Valid ProductDtos.CreateProductRequest req) {
        return map(service.create(req));
    }

    @PutMapping("/{id}")
    public ProductDtos.ProductResponse update(@PathVariable Long id, @RequestBody @Valid ProductDtos.UpdateProductRequest req) {
        return map(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private ProductDtos.ProductResponse map(Product p) {
        return new ProductDtos.ProductResponse(
                p.getId(), p.getName(), p.getSku(), p.getDescription(),
                p.getPrice(), p.getCurrency(), p.getEnabled(),
                p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
