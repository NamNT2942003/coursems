package com.example.coursems.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseStatusUpdateRequest {

    @NotBlank(message = "Trạng thái khóa học không được để trống")
    private String status;
}

