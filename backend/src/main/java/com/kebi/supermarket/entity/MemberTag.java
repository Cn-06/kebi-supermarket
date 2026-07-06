package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MemberTag {
    private Long id;
    private String name;
    private String color;
    private String description;
    private Integer memberCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}