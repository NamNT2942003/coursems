package com.example.coursems.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class NotificationCreateRequest {

    @NotNull(message = "ID người dùng nhận thông báo không được để trống")
    @Positive(message = "ID người dùng phải là số dương")
    private Long userId;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String message;

    private String type;

    private String targetUrl;
}
