package com.example.coursems.controller;

import com.example.coursems.dto.request.UserRegisterRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.UserRegisterResponse;
import com.example.coursems.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
