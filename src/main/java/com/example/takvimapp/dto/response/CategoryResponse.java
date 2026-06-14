package com.example.takvimapp.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CategoryResponse {

    private Long id;
    private String name;
    private String color;
    private Long userId;
    private LocalDateTime createdAt;
}
