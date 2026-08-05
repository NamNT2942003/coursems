package com.example.coursems.dto.request;

import com.example.coursems.entities.CourseStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseUpdateRequest {

    @NotBlank(message = "Tiêu đề khóa học không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Vui lòng chỉ định ID của giảng viên")
    private Long teacherId;

    @NotNull(message = "Giá khóa học không được để trống")
    @Min(value = 0, message = "Giá khóa học không được nhỏ hơn 0")
    private BigDecimal price;

    @Min(value = 1, message = "Thời lượng khóa học tối thiểu là 1 giờ")
    private Integer durationHours;

}