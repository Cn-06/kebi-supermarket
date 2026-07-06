package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SalesOrder {
    private Long id;
    private String orderNo;
    private Long memberId;
    private Double totalAmount;
    private Double discountAmount;
    private Double payAmount;
    private String payMethod;
    private String status;
    private String remark;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String memberName;
    private String phone;
    private String address;
    private String paymentStatus;
}