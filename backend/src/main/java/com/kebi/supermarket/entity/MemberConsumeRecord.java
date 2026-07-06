package com.kebi.supermarket.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MemberConsumeRecord {
    private Long id;
    private Long memberId;
    private String memberName;
    private String orderNo;
    private BigDecimal amount;
    private Integer pointsEarned;
    private Integer pointsUsed;
    private BigDecimal actualPay;
    private String paymentMethod;
    private String goodsCategory;
    private String tags;
    private LocalDateTime consumeTime;
    private LocalDateTime createdAt;
}