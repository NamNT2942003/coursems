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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test Cases cho chức năng Verify Token (Protected Endpoint)
 * Endpoint: GET /api/v1/user/verify
 */
@WebMvcTest(UserController.class)
@DisplayName("User Verify Token API Test Cases")
class UserControllerVerifyTest {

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
        validToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.valid.token";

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
    @DisplayName("TC-USER-VERIFY-01: Xác thực token thành công với token hợp lệ")
    @WithMockUser(username = "student01", roles = "STUDENT")
    void testVerifyTokenSuccess() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenReturn(successVerifyResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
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

    // ==================== UNAUTHORIZED ====================

    @Test
    @DisplayName("TC-USER-VERIFY-02: Xác thực thất bại - Không có token (401)")
    void testVerifyFail_NoToken() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC-USER-VERIFY-03: Xác thực thất bại - Token không hợp lệ")
    @WithMockUser
    void testVerifyFail_InvalidToken() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Chuỗi JWT không đúng"));

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer invalid.token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Chuỗi JWT không đúng")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("TC-USER-VERIFY-04: Xác thực thất bại - Token đã hết hạn")
    @WithMockUser
    void testVerifyFail_ExpiredToken() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Chuỗi JWT hết hạn"));

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Chuỗi JWT hết hạn")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== NOT FOUND ====================

    @Test
    @DisplayName("TC-USER-VERIFY-05: Xác thực thất bại - User không tồn tại")
    @WithMockUser
    void testVerifyFail_UserNotFound() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new ResourceNotFoundException("Không tìm thấy người dùng với username: deleteduser"));

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Không tìm thấy người dùng với username: deleteduser")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== BUSINESS LOGIC ====================

    @Test
    @DisplayName("TC-USER-VERIFY-06: Xác thực thất bại - Tài khoản bị vô hiệu hóa")
    @WithMockUser
    void testVerifyFail_AccountDisabled() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenThrow(new JWTException("Tài khoản đã bị vô hiệu hóa"));

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Tài khoản đã bị vô hiệu hóa")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ==================== ROLES ====================

    @Test
    @DisplayName("TC-USER-VERIFY-07: Student role có thể verify token")
    @WithMockUser(username = "student01", roles = "STUDENT")
    void testVerifySuccess_StudentRole() throws Exception {
        // Given
        when(userService.verifyToken(anyString()))
                .thenReturn(successVerifyResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    @DisplayName("TC-USER-VERIFY-08: Instructor role có thể verify token")
    @WithMockUser(username = "instructor01", roles = "INSTRUCTOR")
    void testVerifySuccess_InstructorRole() throws Exception {
        // Given
        TokenVerifyResponse instructorResponse = TokenVerifyResponse.builder()
                .valid(true)
                .username("instructor01")
                .email("instructor01@example.com")
                .fullName("Nguyen Van B")
                .role(Role.INSTRUCTOR)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userService.verifyToken(anyString()))
                .thenReturn(instructorResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.role", is("INSTRUCTOR")));
    }

    @Test
    @DisplayName("TC-USER-VERIFY-09: Admin role có thể verify token")
    @WithMockUser(username = "admin01", roles = "ADMIN")
    void testVerifySuccess_AdminRole() throws Exception {
        // Given
        TokenVerifyResponse adminResponse = TokenVerifyResponse.builder()
                .valid(true)
                .username("admin01")
                .email("admin01@example.com")
                .fullName("Admin User")
                .role(Role.ADMIN)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userService.verifyToken(anyString()))
                .thenReturn(adminResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/user/verify")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.role", is("ADMIN")));
    }
}
