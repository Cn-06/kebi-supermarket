package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Warehouse {
    private Long id;
    private String name;
    private String address;
    private Long managerId;
    private Integer capacity;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}