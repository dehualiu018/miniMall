package com.example.minimall.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {

    private Long id;
    private String username;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
