package com.example.coursems.dto.response;

import com.example.coursems.entities.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CourseResponse {
    private Long courseId;
    private String title;
    private String description;
    private Long teacherId;
    private String teacherName;

    private BigDecimal price;

    private Integer durationHours;

    // Có thể dùng thẳng Enum CourseStatus hoặc để kiểu String
    private CourseStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
