package com.coffeeandcode.app.features.products.repo;

import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.domain.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
            String name, String sku, Pageable pageable);

    boolean existsBySku(String sku); // si activás SKU único
    Page<Product> findByStatusAndEnabledAndNameContainingIgnoreCaseOrStatusAndEnabledAndSkuContainingIgnoreCase(
            ProductStatus s1, boolean e1, String q1, ProductStatus s2, boolean e2, String q2, Pageable p);

    Optional<Product> findBySlugAndStatusAndEnabled(String slug, ProductStatus status, boolean enabled);
}
