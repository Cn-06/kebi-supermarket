package com.kebi.supermarket.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Member {
    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String password;
    private String email;
    private LocalDate birthday;
    private Integer points;
    private String level;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}