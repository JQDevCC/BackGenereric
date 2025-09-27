package com.coffeeandcode.app.features.products.service;

import com.coffeeandcode.app.common.Slugify;
import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.repo.ProductRepository;
import com.coffeeandcode.app.features.products.web.ProductDtos;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo){ this.repo = repo; }

    public Product create(ProductDtos.CreateProductRequest req) {
        var p = new Product();
        p.setName(req.name().trim());
        p.setSku(req.sku()==null ? null : req.sku().trim());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setCurrency(req.currency()==null ? "ARS" : req.currency().toUpperCase());
        p.setEnabled(req.enabled()==null ? true : req.enabled());
        return repo.save(p);
    }

    public Product update(Long id, ProductDtos.UpdateProductRequest req) {
        var p = repo.findById(id).orElseThrow(() -> notFound(id));
        if (req.name()!=null) p.setName(req.name().trim());
        if (req.sku()!=null)  p.setSku(req.sku().trim());
        if (req.description()!=null) p.setDescription(req.description());
        if (req.price()!=null) p.setPrice(req.price());
        if (req.currency()!=null) p.setCurrency(req.currency().toUpperCase());
        if (Objects.nonNull(req.enabled())) p.setEnabled(req.enabled());
        if (req.slug() != null)              p.setSlug(Slugify.slug(req.slug()));   // normaliza
        if (req.metaTitle() != null)         p.setMetaTitle(req.metaTitle());
        if (req.metaDescription() != null)   p.setMetaDescription(req.metaDescription());
        if (req.status() != null)            p.setStatus(req.status());
        return repo.save(p);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw notFound(id);
        repo.deleteById(id);
    }

    private ResponseStatusException notFound(Long id){
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id);
    }
}