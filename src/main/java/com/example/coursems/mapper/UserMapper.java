package com.example.coursems.mapper;

import com.example.coursems.dto.request.UserCreateRequest;
import com.example.coursems.dto.request.UserRegisterRequest;
import com.example.coursems.dto.response.UserResponse;
import com.example.coursems.dto.response.UserRegisterResponse;
import com.example.coursems.entities.Role;
import com.example.coursems.entities.User;

public class UserMapper {
    public static User toEntity(UserRegisterRequest request) {
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .role(Role.STUDENT)
                .build();
    }

    public static User fromCreateRequest(UserCreateRequest request) {
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .role(request.getRole())
                .build();
    }
    public static UserRegisterResponse toRegisterResponse(User user) {
        return UserRegisterResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }

    public static UserResponse toUserProfileResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
