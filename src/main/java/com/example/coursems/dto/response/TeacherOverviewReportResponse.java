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
public class TeacherOverviewReportResponse {
    private Long teacherId;
    private String teacherName;
    private String email;
    private Integer totalCourses;
    private Integer publishedCoursesCount;
    private Integer draftCoursesCount;
    private Integer archivedCoursesCount;
    private Long totalStudentsEnrolled;
    private List<TeacherCourseSummaryResponse> courses;
}
