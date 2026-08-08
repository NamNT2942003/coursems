package com.example.coursems.dto.response;

import com.example.coursems.entities.CourseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopCourseResponse {
    private Long courseId;
    private String title;
    private String description;
    private BigDecimal price;
    private CourseStatus status;
    private String teacherName;
    private Long totalEnrollments;
}
