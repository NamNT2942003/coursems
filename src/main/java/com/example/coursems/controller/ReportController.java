package com.example.coursems.controller;

import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.StudentReportResponse;
import com.example.coursems.dto.response.TeacherOverviewReportResponse;
import com.example.coursems.dto.response.TopCourseResponse;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/top_courses")
    public ResponseEntity<ApiResponse<List<TopCourseResponse>>> getTopCourses(
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<TopCourseResponse> topCourses = reportService.getTopCourses(limit);
        ApiResponse<List<TopCourseResponse>> response = ApiResponse.success(
                "Lấy danh sách khóa học phổ biến thành công",
                topCourses);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/student_progress/{studentId}")
    public ResponseEntity<ApiResponse<StudentReportResponse>> getStudentProgress(
            @PathVariable Long studentId
    ) {
        if (studentId == null || studentId <= 0) {
            throw new ValidationException("studentId", "ID sinh viên phải là số dương");
        }
        StudentReportResponse report = reportService.getStudentProgress(studentId);
        ApiResponse<StudentReportResponse> response = ApiResponse.success(
                "Lấy thống kê tiến độ học của sinh viên thành công",
                report);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/teacher_courses_overview/{teacherId}")
    public ResponseEntity<ApiResponse<TeacherOverviewReportResponse>> getTeacherOverviewReport(
            @PathVariable Long teacherId
    ) {
        if (teacherId == null || teacherId <= 0) {
            throw new ValidationException("teacherId", "ID giảng viên phải là số dương");
        }
        TeacherOverviewReportResponse report = reportService.getTeacherOverviewReport(teacherId);
        ApiResponse<TeacherOverviewReportResponse> response = ApiResponse.success(
                "Lấy báo cáo tổng quan giảng viên thành công",
                report);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
