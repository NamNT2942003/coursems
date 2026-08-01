package com.example.coursems.mapper;

import com.example.coursems.dto.request.UserRegisterRequest;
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
    public static UserRegisterResponse toRegisterResponse(User user) {
        return UserRegisterResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }

}
