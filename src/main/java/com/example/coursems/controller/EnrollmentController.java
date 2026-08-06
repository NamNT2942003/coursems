package com.example.coursems.controller;

import com.example.coursems.dto.request.EnrollmentRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.EnrollmentResponse;
import com.example.coursems.service.EnrollmentsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollments")
public class EnrollmentController {
    @Autowired
    private EnrollmentsService enrollmentsService;

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getAllEnrollments() {
        List<EnrollmentResponse> enrollments = enrollmentsService.getMyEnrollments();
        ApiResponse<List<EnrollmentResponse>> response = ApiResponse.success(
                "Lấy danh sách đăng ký thành công",
                enrollments);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollInCourse(
           @Valid @RequestBody EnrollmentRequest request
    ) {
        EnrollmentResponse enrollment = enrollmentsService.enrollInCourse(request);
        ApiResponse<EnrollmentResponse> response = ApiResponse.success(
                "Đăng ký khóa học thành công",
                enrollment);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/{enrollmentId}")
    public ResponseEntity<ApiResponse<EnrollmentDetailResponse>> getEnrollmentDetail(@PathVariable Long enrollmentId) {
        EnrollmentDetailResponse enrollment = enrollmentsService.getEnrollmentDetail(enrollmentId);
        ApiResponse<EnrollmentDetailResponse> response = ApiResponse.success(
                "Lấy chi tiết thông tin đăng ký thành công",
                enrollment);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasRole('STUDENT')")
    @PutMapping("/{enrollmentId}/complete_lesson/{lessonId}")
    public ResponseEntity<ApiResponse<EnrollmentDetailResponse>> completeLesson(
            @PathVariable Long enrollmentId,
            @PathVariable Long lessonId
    ) {
        EnrollmentDetailResponse result = enrollmentsService.completeLesson(enrollmentId, lessonId);
        ApiResponse<EnrollmentDetailResponse> response = ApiResponse.success(
                "Hoàn thành bài học thành công",
                result);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
