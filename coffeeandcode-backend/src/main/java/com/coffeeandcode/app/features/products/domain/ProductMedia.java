package com.coffeeandcode.app.features.products.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Data
@Entity
@Table(name="product_media")
public class ProductMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="product_id", nullable=false)
    private Product product;

    @Column(nullable=false, length=10)
    private String type; // "IMAGE" | "VIDEO"

    @Column(name="storage_provider", nullable=false, length=20)
    private String storageProvider; // "LOCAL" | "S3" | "EXTERNAL"

    @Column(nullable=false, length=1000)
    private String url;

    @Column(length=255)
    private String filename;

    @Column(name="mime_type", length=100)
    private String mimeType;

    @Column(name="size_bytes")
    private Long sizeBytes;

    private Integer width;
    private Integer height;
    @Column(name="duration_sec")
    private Integer durationSec;

    @Column(name="alt_text", length=255)
    private String altText;

    @Column(name="is_primary", nullable=false, columnDefinition = "TINYINT(1)")
    private Boolean primary = false;

    @Column(name="sort_order", nullable=false)
    private Integer sortOrder = 0;

    @Column(name="created_at", updatable=false)
    private Instant createdAt = Instant.now();

}
