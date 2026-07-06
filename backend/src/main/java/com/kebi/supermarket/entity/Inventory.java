package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Inventory {
    private Long id;
    private Long productId;
    private Long warehouseId;
    private Integer quantity;
    private Integer minStock;
    private Integer maxStock;
    private LocalDateTime lastUpdated;
    
    private String productName;
    private String warehouseName;
    private String unit;
}