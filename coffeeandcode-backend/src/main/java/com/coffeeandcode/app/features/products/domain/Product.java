package com.coffeeandcode.app.features.products.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
@Data
@Entity @Table(name="products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=200)
    private String name;

    @Column(length=80)
    private String sku;

    @Column(length=1000)
    private String description;

    @Column(nullable=false, precision=15, scale=2)
    private BigDecimal price;

    @Column(nullable=false, length=3)
    private String currency = "ARS";

    @Column(nullable=false, columnDefinition="TINYINT(1)")
    private Boolean enabled = true;

    @Column(name="created_at", updatable=false)
    private Instant createdAt = Instant.now();

    @Column(name="updated_at")
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate(){ this.updatedAt = Instant.now(); }

    @Column(length=220, unique = true)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status = ProductStatus.DRAFT;

    @Column(name="meta_title", length=255)
    private String metaTitle;

    @Column(name="meta_description", length=500)
    private String metaDescription;

}