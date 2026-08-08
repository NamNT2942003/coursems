package com.example.coursems.controller;

import com.example.coursems.dto.request.UpdateUserRequest;
import com.example.coursems.dto.request.UpdateUserRoleRequest;
import com.example.coursems.dto.request.UpdateUserStatusRequest;
import com.example.coursems.dto.request.UserCreateRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.PageResponse;
import com.example.coursems.dto.response.UserResponse;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        // Validate page
        if (page < 0) {
            throw new ValidationException("page", "Số trang phải lớn hơn hoặc bằng 0");
        }
        // Validate size
        if (size < 1) {
            throw new ValidationException("size", "Kích thước trang phải lớn hơn hoặc bằng 1");
        }
        if (size > 100) {
            throw new ValidationException("size", "Kích thước trang không được vượt quá 100");
        }
        PageResponse<UserResponse> users = userService.getAllUsers(role, isActive, page, size);
        ApiResponse<PageResponse<UserResponse>> response = ApiResponse.success(
                "Lấy danh sách người dùng thành công",
                users);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(params = {"status"})
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsersByStatus(
            @RequestParam Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        // Validate page
        if (page < 0) {
            throw new ValidationException("page", "Số trang phải lớn hơn hoặc bằng 0");
        }
        // Validate size
        if (size < 1) {
            throw new ValidationException("size", "Kích thước trang phải lớn hơn hoặc bằng 1");
        }
        if (size > 100) {
            throw new ValidationException("size", "Kích thước trang không được vượt quá 100");
        }
        PageResponse<UserResponse> users = userService.getAllUsersByStatus(status, page, size);
        ApiResponse<PageResponse<UserResponse>> response = ApiResponse.success(
                "Lấy danh sách người dùng theo trạng thái thành công",
                users);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("userId", "ID người dùng phải là số dương");
        }
        UserResponse user = userService.getUserById(userId);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Lấy thông tin người dùng thành công",
                user);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse user = userService.createUser(request);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Tạo người dùng thành công",
                user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("userId", "ID người dùng phải là số dương");
        }
        UserResponse updatedUser = userService.updateUserRole(userId, request);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Cập nhật vai trò người dùng thành công",
                updatedUser);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest isActive) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("userId", "ID người dùng phải là số dương");
        }
        UserResponse updatedUser = userService.updateUserStatus(userId, isActive);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Cập nhật trạng thái người dùng thành công",
                updatedUser);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("userId", "ID người dùng phải là số dương");
        }
        userService.deleteUser(userId);
        ApiResponse<Void> response = ApiResponse.success(
                "Xóa người dùng " + userId + " thành công",
                null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("userId", "ID người dùng phải là số dương");
        }
        UserResponse updatedUser = userService.UpdateUser(userId, request);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Cập nhật thông tin người dùng thành công",
                updatedUser);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
