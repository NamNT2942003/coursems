package com.example.coursems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentReportResponse {
    private Long studentId;
    private String studentName;
    private String email;
    private Integer totalEnrolledCourses;
    private Integer completedCoursesCount;
    private List<EnrollmentDetailResponse> coursesProgress;
}
