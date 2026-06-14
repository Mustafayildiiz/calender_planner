package com.example.takvimapp.repository;

import com.example.takvimapp.entity.Category;
import com.example.takvimapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUser(User user);

    List<Category> findByUser_Username(String username);

    Optional<Category> findByIdAndUser_Username(Long id, String username);
}
