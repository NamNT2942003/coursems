package com.example.coursems.controller;

import com.example.coursems.dto.response.TokenVerifyResponse;
import com.example.coursems.entities.Role;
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

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test Cases cho chức năng Verify Token
 * Endpoint: POST /api/v1/auth/verify
 */
@WebMvcTest(AuthController.class)
@DisplayName("Verify Token API Test Cases")
class AuthControllerVerifyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private String validToken;
    private TokenVerifyResponse successVerifyResponse;

    @BeforeEach
    void setUp() {
        validToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJzdHVkZW50MDEiLCJpYXQiOjE2NDA5OTUyMDAsImV4cCI6MTY0MDk5ODgwMH0.fake_signature";

        successVerifyResponse = TokenVerifyResponse.builder()
                .valid(true)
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
    @DisplayName("TC-VERIFY-01: Xác thực token thành công")
    @WithMockUser
    void testVerifyTokenSuccess() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenReturn(successVerifyResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Token hợp lệ")))
                .andExpect(jsonPath("$.data.valid", is(true)))
                .andExpect(jsonPath("$.data.username", is("student01")))
                .andExpect(jsonPath("$.data.email", is("student01@example.com")))
                .andExpect(jsonPath("$.data.role", is("STUDENT")))
                .andExpect(jsonPath("$.data.isActive", is(true)))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== INVALID INPUT ====================

    @Test
    @DisplayName("TC-VERIFY-02: Xác thực thất bại - Thiếu Authorization header")
    @WithMockUser
    void testVerifyFail_MissingAuthorizationHeader() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC-VERIFY-03: Xác thực thất bại - Authorization header không đúng format (thiếu Bearer)")
    @WithMockUser
    void testVerifyFail_InvalidAuthorizationFormat() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", validToken)  // Thiếu "Bearer " prefix
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("TC-VERIFY-04: Xác thực thất bại - Token rỗng")
    @WithMockUser
    void testVerifyFail_EmptyToken() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Token không được để trống"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer ")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Token không được để trống")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== UNAUTHORIZED / TOKEN ISSUES ====================

    @Test
    @DisplayName("TC-VERIFY-05: Xác thực thất bại - Token không hợp lệ (sai chữ ký)")
    @WithMockUser
    void testVerifyFail_InvalidToken() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Chuỗi JWT không đúng"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + invalidToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Chuỗi JWT không đúng")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-VERIFY-06: Xác thực thất bại - Token đã hết hạn")
    @WithMockUser
    void testVerifyFail_ExpiredToken() throws Exception {
        // Given
        String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.expired.token";
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Chuỗi JWT hết hạn"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + expiredToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Chuỗi JWT hết hạn")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-VERIFY-07: Xác thực thất bại - Token format sai (malformed)")
    @WithMockUser
    void testVerifyFail_MalformedToken() throws Exception {
        // Given
        String malformedToken = "not-a-valid-jwt-format";
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Chuỗi JWT không đúng"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + malformedToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Chuỗi JWT không đúng")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== BUSINESS LOGIC ====================

    @Test
    @DisplayName("TC-VERIFY-08: Xác thực thất bại - User không tồn tại (token hợp lệ nhưng user đã bị xóa)")
    @WithMockUser
    void testVerifyFail_UserNotFound() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new ResourceNotFoundException("Không tìm thấy người dùng với username: deleteduser"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Không tìm thấy người dùng với username: deleteduser")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-VERIFY-09: Xác thực thất bại - Tài khoản bị vô hiệu hóa")
    @WithMockUser
    void testVerifyFail_AccountDisabled() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Tài khoản đã bị vô hiệu hóa"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Tài khoản đã bị vô hiệu hóa")))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== SECURITY ====================

    @Test
    @DisplayName("TC-VERIFY-10: Xác thực thất bại - Thiếu CSRF token")
    @WithMockUser
    void testVerifyFail_MissingCsrfToken() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    // ==================== EDGE CASES ====================

    @Test
    @DisplayName("TC-VERIFY-11: Xác thực thành công với token dài (edge case)")
    @WithMockUser
    void testVerifySuccess_VeryLongToken() throws Exception {
        // Given
        String longToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." + "a".repeat(500);
        when(userService.verifyToken(anyString()))
                .thenReturn(successVerifyResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer " + longToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.valid", is(true)))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-VERIFY-12: Xác thực thất bại - Multiple Bearer prefixes")
    @WithMockUser
    void testVerifyFail_MultipleBearerPrefixes() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/verify")
                        .with(csrf())
                        .header("Authorization", "Bearer Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }
}
