package com.example.coursems.controller;

import com.example.coursems.dto.request.RefreshTokenRequest;
import com.example.coursems.dto.request.UserLogin;
import com.example.coursems.dto.request.UserRegisterRequest;
import com.example.coursems.dto.response.*;
import com.example.coursems.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserRegisterResponse>> register(
            @Valid @RequestBody UserRegisterRequest request) {
        UserRegisterResponse userRegisterResponse = userService.registerUser(request);
        ApiResponse<UserRegisterResponse> response = ApiResponse.success(
                "Đăng ký tài khoản thành công",
                userRegisterResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JWTResponse>> login(
            @Valid @RequestBody UserLogin request) {
        JWTResponse jwtResponse = userService.loginUser(request);
        ApiResponse<JWTResponse> response = ApiResponse.success(
                "Đăng nhập thành công",
                jwtResponse);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<TokenVerifyResponse>> verifyToken(
            @RequestHeader("Authorization") String authHeader) {
        // Lấy token từ header (bỏ "Bearer " prefix)
        String token = authHeader.substring(7);
        
        TokenVerifyResponse verifyResponse = userService.verifyToken(token);
        ApiResponse<TokenVerifyResponse> response = ApiResponse.success(
                "Token hợp lệ",
                verifyResponse);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        String newAccessToken = userService.refreshToken(request.getRefreshToken());
        
        RefreshTokenResponse refreshTokenResponse = RefreshTokenResponse.builder()
                .token(newAccessToken)
                .type("Bearer")
                .build();
        
        ApiResponse<RefreshTokenResponse> response = ApiResponse.success(
                "Làm mới token thành công",
                refreshTokenResponse);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {
        // Lấy token từ header (bỏ "Bearer " prefix)
        String token = authHeader.substring(7);
        UserResponse userProfile = userService.getCurrentUser(token);
        ApiResponse<UserResponse> response = ApiResponse.success(
                "Lấy thông tin người dùng thành công",
                userProfile);
        return ResponseEntity.status(HttpStatus.OK).body(response);

    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {
        String accessToken = authHeader.substring(7);
        userService.logoutUser(accessToken);
        ApiResponse<Void> response = ApiResponse.success(
                "Đăng xuất thành công",
                null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
