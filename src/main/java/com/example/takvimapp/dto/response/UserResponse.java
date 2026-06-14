package com.example.takvimapp.dto.response;

import com.example.takvimapp.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private User.Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
