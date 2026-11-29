package com.velora.dto;

import com.velora.entity.Role;
import com.velora.entity.User;

import java.time.LocalDateTime;

public record UserResponse(Long id,
                           String fullName,
                           String email,
                           String phone,
                           Role role,
                           LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
