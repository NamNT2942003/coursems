package com.example.coursems.service;

import com.example.coursems.dto.response.StudentReportResponse;
import com.example.coursems.dto.response.TeacherOverviewReportResponse;
import com.example.coursems.dto.response.TopCourseResponse;

import java.util.List;

public interface ReportService {
    List<TopCourseResponse> getTopCourses(int limit);
    StudentReportResponse getStudentProgress(Long studentId);
    TeacherOverviewReportResponse getTeacherOverviewReport(Long teacherId);
}
