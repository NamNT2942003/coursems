package com.example.coursems.controller;

import com.example.coursems.dto.request.RefreshTokenRequest;
import com.example.coursems.exception.JWTException;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test Cases cho chức năng Refresh Token
 * Endpoint: POST /api/v1/auth/refresh
 */
@WebMvcTest(AuthController.class)
@DisplayName("Refresh Token API Test Cases")
class AuthControllerRefreshTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private String validRefreshToken;
    private String newAccessToken;

    @BeforeEach
    void setUp() {
        validRefreshToken = "550e8400-e29b-41d4-a716-446655440000";
        newAccessToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.new_token.signature";
    }

    // ==================== HAPPY PATH ====================

    @Test
    @DisplayName("TC-REFRESH-01: Làm mới token thành công với refresh token hợp lệ")
    @WithMockUser
    void testRefreshTokenSuccess() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        when(userService.refreshToken(anyString()))
                .thenReturn(newAccessToken);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Làm mới token thành công")))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.data.token", is(newAccessToken)))
                .andExpect(jsonPath("$.data.type", is("Bearer")))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== INVALID INPUT ====================

    @Test
    @DisplayName("TC-REFRESH-02: Làm mới token thất bại - Thiếu refresh token")
    @WithMockUser
    void testRefreshFail_MissingRefreshToken() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken("")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field", is("refreshToken")))
                .andExpect(jsonPath("$.errors[0].message", is("Refresh token không được để trống")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-REFRESH-03: Làm mới token thất bại - Request body null")
    @WithMockUser
    void testRefreshFail_NullRequestBody() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Dữ liệu không hợp lệ")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-REFRESH-04: Làm mới token thất bại - Invalid JSON format")
    @WithMockUser
    void testRefreshFail_InvalidJsonFormat() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    // ==================== NOT FOUND ====================

    @Test
    @DisplayName("TC-REFRESH-05: Làm mới token thất bại - Refresh token không tồn tại")
    @WithMockUser
    void testRefreshFail_TokenNotFound() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken("non-existent-token-123")
                .build();

        when(userService.refreshToken(anyString()))
                .thenThrow(new ResourceNotFoundException("Refresh token không tồn tại"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Refresh token không tồn tại")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== UNAUTHORIZED / EXPIRED / REVOKED ====================

    @Test
    @DisplayName("TC-REFRESH-06: Làm mới token thất bại - Refresh token đã hết hạn")
    @WithMockUser
    void testRefreshFail_TokenExpired() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        when(userService.refreshToken(anyString()))
                .thenThrow(new JWTException("Refresh token đã hết hạn"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Refresh token đã hết hạn")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-REFRESH-07: Làm mới token thất bại - Refresh token đã bị thu hồi")
    @WithMockUser
    void testRefreshFail_TokenRevoked() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        when(userService.refreshToken(anyString()))
                .thenThrow(new JWTException("Refresh token đã bị thu hồi"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Refresh token đã bị thu hồi")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== BUSINESS LOGIC ====================

    @Test
    @DisplayName("TC-REFRESH-08: Làm mới token thất bại - User không tồn tại")
    @WithMockUser
    void testRefreshFail_UserNotFound() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        when(userService.refreshToken(anyString()))
                .thenThrow(new ResourceNotFoundException("Không tìm thấy người dùng"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Không tìm thấy người dùng")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-REFRESH-09: Làm mới token thất bại - Tài khoản bị vô hiệu hóa")
    @WithMockUser
    void testRefreshFail_AccountDisabled() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        when(userService.refreshToken(anyString()))
                .thenThrow(new JWTException("Tài khoản đã bị vô hiệu hóa"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Tài khoản đã bị vô hiệu hóa")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== SECURITY ====================

    @Test
    @DisplayName("TC-REFRESH-10: Làm mới token thất bại - Thiếu CSRF token")
    @WithMockUser
    void testRefreshFail_MissingCsrfToken() throws Exception {
        // Given
        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken(validRefreshToken)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isForbidden());
    }
}
