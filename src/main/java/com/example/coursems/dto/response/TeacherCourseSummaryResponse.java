package com.example.coursems.dto.response;

import com.example.coursems.entities.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherCourseSummaryResponse {
    private Long courseId;
    private String title;
    private BigDecimal price;
    private CourseStatus status;
    private Long totalLessons;
    private Long totalEnrollments;
    private LocalDateTime createdAt;
}
