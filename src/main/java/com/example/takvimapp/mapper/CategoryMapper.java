package com.example.takvimapp.mapper;

import com.example.takvimapp.dto.response.CategoryResponse;
import com.example.takvimapp.entity.Category;

public class CategoryMapper {

    public static CategoryResponse toResponse(Category category) {
        if (category == null) return null;
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setColor(category.getColor());
        response.setUserId(category.getUser() != null ? category.getUser().getId() : null);
        response.setCreatedAt(category.getCreatedAt());
        return response;
    }
}
