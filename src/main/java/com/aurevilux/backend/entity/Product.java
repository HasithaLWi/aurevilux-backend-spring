package com.aurevilux.backend.entity;

import com.aurevilux.backend.enumaration.ProductCategory;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Double rating = 0.0;

    @Column(name = "reviews_count", nullable = false)
    private Integer reviewsCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductCategory category;

    @Column(name = "category_label")
    private String categoryLabel;

    @Column(length = 500)
    private String description;

    @Column(name = "long_description", columnDefinition = "TEXT")
    private String longDescription;

    @Column(name = "brand")
    private String brand;

    @Column(name = "in_stock", nullable = false)
    private Boolean inStock;

    @Column(name = "is_best_seller", nullable = false)
    private Boolean isBestSeller;

    @Column(name = "is_new_arrival", nullable = false)
    private Boolean isNewArrival;

    // ==========================================
    // Collections & Relationships
    // ==========================================

    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> images;

    @ElementCollection
    @CollectionTable(name = "product_sizes", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "size")
    private List<String> sizes;

    @ElementCollection
    @CollectionTable(name = "product_colors", joinColumns = @JoinColumn(name = "product_id"))
    private List<ProductColor> colors;

    @ElementCollection
    @CollectionTable(name = "product_specifications", joinColumns = @JoinColumn(name = "product_id"))
    private List<ProductSpecification> specifications;

    // For a real e-commerce app, Reviews usually deserve their own full @Entity and a @OneToMany relationship.
    // For simplicity based on your document, I'm mapping it as an embedded collection here.
    @ElementCollection
    @CollectionTable(name = "product_reviews", joinColumns = @JoinColumn(name = "product_id"))
    private List<ProductReview> reviews;

    // ==========================================
    // Enums and Embedded Classes
    // ==========================================



    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductColor {
        @Column(name = "color_name")
        private String name;
        @Column(name = "color_value")
        private String value; // Hex color code
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSpecification {
        @Column(name = "spec_label")
        private String label;
        @Column(name = "spec_value")
        private String value;
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductReview {
        @Column(name = "review_id")
        private String id;

        @Column(name = "reviewer_name")
        private String name;

        private Double rating;

        @Column(name = "review_date")
        private LocalDateTime date;

        @Column(columnDefinition = "TEXT")
        private String comment;
    }
}
