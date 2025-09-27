package com.coffeeandcode.app.features.products.web;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public class ProductDtos {

    public record ProductResponse(
            Long id, String name, String sku, String description,
            BigDecimal price, String currency, Boolean enabled,
            Instant createdAt, Instant updatedAt) {}

    public record CreateProductRequest(
            @NotBlank @Size(max=200) String name,
            @Size(max=80) String sku,
            @Size(max=1000) String description,
            @NotNull @Digits(integer=13, fraction=2) @DecimalMin(value="0.00") BigDecimal price,
            @Size(min=3, max=3) String currency,
            Boolean enabled
    ) {}

    public record UpdateProductRequest(
            @Size(max=200) String name,
            @Size(max=80) String sku,
            @Size(max=1000) String description,
            @Digits(integer=13, fraction=2) @DecimalMin(value="0.00") BigDecimal price,
            @Size(min=3, max=3) String currency,
            Boolean enabled,
            String slug,
            String metaTitle,
            String metaDescription,
            com.coffeeandcode.app.features.products.domain.ProductStatus status
    ) {}
}
