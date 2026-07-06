package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Banner {
    private Long id;
    private String title;
    private String subtitle;
    private String description;
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
