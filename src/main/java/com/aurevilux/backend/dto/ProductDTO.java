package com.aurevilux.backend.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private String id;

    private String name;

    private String slug;

    private BigDecimal price;

    private Double rating;

    private Integer reviewsCount;

    private String category;

    private String categoryLabel;

    private String description;

    private String longDescription;

    private List<String> images;

    private List<ProductColorDTO> colors;

    private List<String> sizes;

    private String brand;

    private Boolean inStock;

    private Boolean isBestSeller;

    private Boolean isNewArrival;

    private List<ProductSpecificationDTO> specifications;

    private List<ProductReviewDTO> reviews;

    // ==========================================
    // Nested DTO Classes
    // ==========================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductColorDTO {

        private String name;

        private String value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductSpecificationDTO {

        private String label;

        private String value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductReviewDTO {
        private String id;

        private String name;

        private Double rating;

        private String date; // Sent as an ISO-8601 String to the frontend

        private String comment;
    }
}