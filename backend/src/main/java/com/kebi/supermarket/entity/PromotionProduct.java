package com.kebi.supermarket.entity;

import lombok.Data;

@Data
public class PromotionProduct {
    private Long id;
    private Long promotionId;
    private Long productId;
    private String productName;
}