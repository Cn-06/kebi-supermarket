package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MemberLevel {
    private Long id;
    private String name;
    private String code;
    private Integer minPoints;
    private Integer maxPoints;
    private Double discount;
    private Integer giftPoints;
    private String privileges;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}