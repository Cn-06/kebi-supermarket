package com.kebi.supermarket.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Promotion {
    private Long id;
    private String name;
    private String type;
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private Long giftProductId;
    private Integer giftQuantity;
    private Integer pointMultiplier;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}