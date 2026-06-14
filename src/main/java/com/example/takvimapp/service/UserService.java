package com.example.takvimapp.service;

import com.example.takvimapp.dto.request.RegisterRequest;
import com.example.takvimapp.dto.response.UserResponse;
import com.example.takvimapp.entity.User;

public interface UserService {

    UserResponse register(RegisterRequest request);

    User findByUsername(String username);

    UserResponse findResponseByUsername(String username);
}
