package com.coffeeandcode.app.features.products.repo;

import com.coffeeandcode.app.features.products.domain.Product;
import com.coffeeandcode.app.features.products.domain.ProductMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {
    List<ProductMedia> findByProductOrderBySortOrderAscIdAsc(Product product);
    long countByProduct(Product product);
}
