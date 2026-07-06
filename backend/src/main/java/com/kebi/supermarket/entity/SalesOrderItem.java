package com.kebi.supermarket.entity;

import lombok.Data;

@Data
public class SalesOrderItem {
    private Long id;
    private Long orderId;
    private Long productId;
    private Integer quantity;
    private Double unitPrice;
    private Double amount;
    private Double discount;
}