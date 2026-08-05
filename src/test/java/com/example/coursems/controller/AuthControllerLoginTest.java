package com.example.coursems.controller;

import com.example.coursems.dto.request.UserLogin;
import com.example.coursems.dto.response.JWTResponse;
import com.example.coursems.entities.Role;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test Cases cho chức năng Login
 * Endpoint: POST /api/v1/auth/login
 */
@WebMvcTest(AuthController.class)
@DisplayName("Login API Test Cases")
class AuthControllerLoginTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserLogin validLoginRequest;
    private JWTResponse successJwtResponse;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu test hợp lệ
        validLoginRequest = UserLogin.builder()
                .username("student01")
                .password("password123")
                .build();

        // Response mẫu khi đăng nhập thành công
        successJwtResponse = JWTResponse.builder()
                .token("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
                .type("Bearer")
                .username("student01")
                .email("student01@example.com")
                .fullName("Nguyen Van A")
                .role(Role.STUDENT)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ==================== HAPPY PATH ====================

    @Test
    @DisplayName("TC-LOGIN-01: Đăng nhập thành công với username và password hợp lệ")
    @WithMockUser
    void testLoginSuccess() throws Exception {
        // Given
        when(userService.loginUser(any(UserLogin.class)))
                .thenReturn(successJwtResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Đăng nhập thành công")))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.data.type", is("Bearer")))
                .andExpect(jsonPath("$.data.username", is("student01")))
                .andExpect(jsonPath("$.data.email", is("student01@example.com")))
                .andExpect(jsonPath("$.data.role", is("STUDENT")))
                .andExpect(jsonPath("$.data.isActive", is(true)))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== INVALID INPUT ====================

    @Test
    @DisplayName("TC-LOGIN-02: Đăng nhập thất bại - Thiếu username")
    @WithMockUser
    void testLoginFail_MissingUsername() throws Exception {
        // Given
        UserLogin invalidRequest = UserLogin.builder()
                .username("")  // Username trống
                .password("password123")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field", is("username")))
                .andExpect(jsonPath("$.errors[0].message", is("Username không được để trống")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-03: Đăng nhập thất bại - Thiếu password")
    @WithMockUser
    void testLoginFail_MissingPassword() throws Exception {
        // Given
        UserLogin invalidRequest = UserLogin.builder()
                .username("student01")
                .password("")  // Password trống
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field", is("password")))
                .andExpect(jsonPath("$.errors[0].message", is("Mật khẩu không được để trống")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-04: Đăng nhập thất bại - Thiếu cả username và password")
    @WithMockUser
    void testLoginFail_MissingBothFields() throws Exception {
        // Given
        UserLogin invalidRequest = UserLogin.builder()
                .username("")
                .password("")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-05: Đăng nhập thất bại - Request body null")
    @WithMockUser
    void testLoginFail_NullRequestBody() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-06: Đăng nhập thất bại - Invalid JSON format")
    @WithMockUser
    void testLoginFail_InvalidJsonFormat() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    // ==================== UNAUTHORIZED / AUTHENTICATION ====================

    @Test
    @DisplayName("TC-LOGIN-07: Đăng nhập thất bại - Sai password")
    @WithMockUser
    void testLoginFail_WrongPassword() throws Exception {
        // Given
        UserLogin wrongPasswordRequest = UserLogin.builder()
                .username("student01")
                .password("wrongpassword")
                .build();

        when(userService.loginUser(any(UserLogin.class)))
                .thenThrow(new BadCredentialsException("Thông tin đăng nhập không chính xác"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrongPasswordRequest)))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Thông tin đăng nhập không chính xác")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-08: Đăng nhập thất bại - Username không tồn tại")
    @WithMockUser
    void testLoginFail_UserNotFound() throws Exception {
        // Given
        UserLogin nonExistentUserRequest = UserLogin.builder()
                .username("nonexistentuser")
                .password("password123")
                .build();

        when(userService.loginUser(any(UserLogin.class)))
                .thenThrow(new ResourceNotFoundException("Không tìm thấy người dùng với username: nonexistentuser"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nonExistentUserRequest)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Không tìm thấy người dùng với username: nonexistentuser")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== BUSINESS LOGIC / CONFLICT ====================

    @Test
    @DisplayName("TC-LOGIN-09: Đăng nhập thất bại - Tài khoản bị vô hiệu hóa")
    @WithMockUser
    void testLoginFail_AccountDisabled() throws Exception {
        // Given
        UserLogin disabledAccountRequest = UserLogin.builder()
                .username("disableduser")
                .password("password123")
                .build();

        when(userService.loginUser(any(UserLogin.class)))
                .thenThrow(new BadCredentialsException("Tài khoản của bạn đã bị vô hiệu hóa"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disabledAccountRequest)))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Tài khoản của bạn đã bị vô hiệu hóa")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-LOGIN-10: Đăng nhập thành công với username có khoảng trắng đầu cuối")
    @WithMockUser
    void testLoginSuccess_UsernameWithWhitespace() throws Exception {
        // Given
        UserLogin trimmedRequest = UserLogin.builder()
                .username("  student01  ")
                .password("password123")
                .build();

        when(userService.loginUser(any(UserLogin.class)))
                .thenReturn(successJwtResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(trimmedRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Đăng nhập thành công")))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== SECURITY / CSRF ====================

    @Test
    @DisplayName("TC-LOGIN-11: Đăng nhập thất bại - Thiếu CSRF token")
    @WithMockUser
    void testLoginFail_MissingCsrfToken() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    // ==================== EDGE CASES ====================

    @Test
    @DisplayName("TC-LOGIN-12: Đăng nhập thất bại - Username chứa ký tự đặc biệt SQL injection")
    @WithMockUser
    void testLoginFail_SqlInjectionAttempt() throws Exception {
        // Given
        UserLogin sqlInjectionRequest = UserLogin.builder()
                .username("admin' OR '1'='1")
                .password("password123")
                .build();

        when(userService.loginUser(any(UserLogin.class)))
                .thenThrow(new ResourceNotFoundException("Không tìm thấy người dùng với username: admin' OR '1'='1"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sqlInjectionRequest)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
