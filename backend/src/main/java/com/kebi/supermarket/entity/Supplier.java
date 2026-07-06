package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Supplier {
    private Long id;
    private String name;
    private String contactName;
    private String phone;
    private String email;
    private String address;
    private String taxId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}