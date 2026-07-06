package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String sku;
    private String name;
    private Long categoryId;
    private Long supplierId;
    private String unit;
    private Double purchasePrice;
    private Double salePrice;
    private Integer stock;
    private String description;
    private String imageUrl;
    private String status;
    private Integer salesCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}