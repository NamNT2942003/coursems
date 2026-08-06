package com.example.coursems.dto.response;

import com.example.coursems.entities.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class EnrollmentDetailResponse {
    private Long enrollmentId;
    private Long courseId;
    private String courseTitle;
    private EnrollmentStatus status;
    private BigDecimal progressPercentage;

    private List<LessonProgressResponse> lessonsProgress;
}
