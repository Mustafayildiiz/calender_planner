package com.example.takvimapp.service;

import com.example.takvimapp.dto.request.CategoryRequest;
import com.example.takvimapp.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> findAllByCurrentUser(String username);

    CategoryResponse findById(Long id, String username);

    CategoryResponse save(CategoryRequest request, String username);

    CategoryResponse update(Long id, CategoryRequest request, String username);

    void delete(Long id, String username);
}
