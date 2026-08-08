package com.example.coursems.service;

import com.example.coursems.dto.request.*;
import com.example.coursems.dto.response.*;

public interface UserService {
    UserRegisterResponse registerUser(UserRegisterRequest request);

    JWTResponse loginUser(UserLogin request);

    TokenVerifyResponse verifyToken(String token);

    String refreshToken(String refreshToken);

    UserResponse getCurrentUser(String token);

    PageResponse<UserResponse> getAllUsers(String role, Boolean isActive, int page, int size);

    PageResponse<UserResponse> getAllUsersByStatus(Boolean isActive, int page, int size);

    UserResponse getUserById(Long userId);

    UserResponse createUser(UserCreateRequest request);

    UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request);

    UserResponse UpdateUser(Long userId, UpdateUserRequest request);

    UserResponse updateUserStatus(Long userId, UpdateUserStatusRequest isActive);

    void deleteUser(Long userId);

    void changePassword(Long userId, ChangePasswordRequest request);

    void logoutUser(String accessToken);
}
