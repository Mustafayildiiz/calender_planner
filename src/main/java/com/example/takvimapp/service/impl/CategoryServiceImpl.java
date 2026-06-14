package com.example.takvimapp.service.impl;

import com.example.takvimapp.dto.request.CategoryRequest;
import com.example.takvimapp.dto.response.CategoryResponse;
import com.example.takvimapp.entity.Category;
import com.example.takvimapp.entity.User;
import com.example.takvimapp.exception.BusinessException;
import com.example.takvimapp.exception.ResourceNotFoundException;
import com.example.takvimapp.exception.UnauthorizedAccessException;
import com.example.takvimapp.mapper.CategoryMapper;
import com.example.takvimapp.repository.CategoryRepository;
import com.example.takvimapp.repository.UserRepository;
import com.example.takvimapp.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAllByCurrentUser(String username) {
        return categoryRepository.findByUser_Username(username)
                .stream()
                .map(CategoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id, String username) {
        Category category = categoryRepository.findByIdAndUser_Username(id, username)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadi: " + id));
        return CategoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse save(CategoryRequest request, String username) {
        validateColor(request.getColor());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanici bulunamadi: " + username));

        Category category = Category.builder()
                .name(request.getName())
                .color(request.getColor())
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();

        categoryRepository.save(category);
        return CategoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request, String username) {
        validateColor(request.getColor());

        Category category = categoryRepository.findByIdAndUser_Username(id, username)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadi: " + id));

        category.setName(request.getName());
        category.setColor(request.getColor());
        categoryRepository.save(category);
        return CategoryMapper.toResponse(category);
    }

    @Override
    public void delete(Long id, String username) {
        Category category = categoryRepository.findByIdAndUser_Username(id, username)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadi: " + id));

        if (category.getEvents() != null && !category.getEvents().isEmpty()) {
            throw new BusinessException("Bu kategoriye ait etkinlikler bulundugu icin silinemiyor. Lutfen once ilgili etkinliklerin kategorisini degistirin veya silin.");
        }

        categoryRepository.delete(category);
    }

    private void validateColor(String color) {
        if (color == null || !color.startsWith("#")) {
            throw new BusinessException("Renk kodu '#' ile baslamalidir. Ornek: #3788d8");
        }
    }
}
