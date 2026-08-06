package com.example.coursems.dto.response;

import com.example.coursems.entities.EnrollmentStatus;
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
public class EnrollmentResponse {
    private Long enrollmentId;
    private Long courseId;
    private String courseTitle;
    private String teacherName;
    private LocalDateTime enrollmentDate;
    private EnrollmentStatus status;
    private BigDecimal progressPercentage;
}
