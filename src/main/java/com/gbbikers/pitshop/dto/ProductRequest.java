package com.gbbikers.pitshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String brand;
    @NotBlank
    private String category;
    @NotNull
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String badge;
    private String description;
    private String emoji;
    private String imageUrl;
    private Boolean inStock;
    private Integer stockQuantity;
}
