package com.example.coursems.controller;

import com.example.coursems.dto.request.CourseCreateRequest;
import com.example.coursems.dto.request.CourseStatusUpdateRequest;
import com.example.coursems.dto.request.CourseUpdateRequest;
import com.example.coursems.dto.request.LessonCreateRequest;
import com.example.coursems.dto.request.ReviewCreateRequest;
import com.example.coursems.dto.response.*;
import com.example.coursems.entities.CourseStatus;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {
    @Autowired
    private CourseService courseService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses(
            @RequestParam(required = false) String status
    ) {

        List<CourseResponse> courses = courseService.getAllCourses(status);
        ApiResponse<List<CourseResponse>> response = ApiResponse.success(
                "Lấy danh sách khóa học thành công",
                courses);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("{courseId}")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> getCourseDetail(
            @PathVariable Long courseId
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        CourseDetailResponse courseDetail = courseService.getCourseDetail(courseId);
        ApiResponse<CourseDetailResponse> response = ApiResponse.success(
                "Lấy chi tiết khóa học thành công",
                courseDetail);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CourseCreateRequest request
    ) {
        CourseResponse course = courseService.createCourse(request);
        ApiResponse<CourseResponse> response = ApiResponse.success(
                "Tạo khóa học thành công",
                course);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("{courseId}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseUpdateRequest request
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }

        CourseResponse course = courseService.updateCourse(courseId, request);
        ApiResponse<CourseResponse> response = ApiResponse.success(
                "Cập nhật khóa học thành công",
                course);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("{courseId}/status")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourseStatus(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseStatusUpdateRequest request
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        CourseResponse course = courseService.updateCourseStatus(courseId, request);
        ApiResponse<CourseResponse> response = ApiResponse.success(
                "Cập nhật trạng thái khóa học thành công",
                course);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("{courseId}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(
            @PathVariable Long courseId
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        courseService.deleteCourse(courseId);
        ApiResponse<Void> response = ApiResponse.success("Xóa khóa học thành công", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


    @PreAuthorize("isAuthenticated()")
    @GetMapping("{courseId}/lessons")
    public ResponseEntity<ApiResponse<List<LessonResponse>>> getLessonsByCourseId(
            @PathVariable Long courseId
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        List<LessonResponse> lessons = courseService.getLessonsByCourseId(courseId);
        ApiResponse<List<LessonResponse>> response = ApiResponse.success("Lấy bài học thành công", lessons);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PostMapping("{courseId}/lessons")
    public ResponseEntity<ApiResponse<LessonDetailResponse>> addLessonToCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody LessonCreateRequest request
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        LessonDetailResponse lesson = courseService.addLessonToCourse(courseId, request);
        ApiResponse<LessonDetailResponse> response = ApiResponse.success("Thêm bài học thành công", lesson);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(params = "search")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> searchCourses(
            @RequestParam("search") String search
    ) {
        List<CourseResponse> courses = courseService.searchCourses(search);
        ApiResponse<List<CourseResponse>> response = ApiResponse.success(
                "Tìm kiếm khóa học thành công",
                courses);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(params = "teacher_id")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByTeacherId(
            @RequestParam("teacher_id") Long teacherId
    ) {
        if (teacherId == null || teacherId <= 0) {
            throw new ValidationException("teacher_id", "ID giảng viên phải là số dương");
        }
        List<CourseResponse> courses = courseService.getCoursesByTeacherId(teacherId);
        ApiResponse<List<CourseResponse>> response = ApiResponse.success(
                "Lấy khóa học theo giảng viên thành công",
                courses);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping(params = "status")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByStatus(
            @RequestParam("status") CourseStatus status
    ) {
        List<CourseResponse> courses = courseService.getCoursesByStatus(status);
        ApiResponse<List<CourseResponse>> response = ApiResponse.success(
                "Lấy khóa học theo trạng thái thành công",
                courses);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("{courseId}/reviews")
    public ResponseEntity<ApiResponse<List<ReviewsResponse>>> getReviewsByCourseId(
            @PathVariable Long courseId
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        List<ReviewsResponse> reviews = courseService.getReviewsByCourseId(courseId);
        ApiResponse<List<ReviewsResponse>> response = ApiResponse.success("Lấy danh sách đánh giá thành công", reviews);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("{courseId}/reviews")
    public ResponseEntity<ApiResponse<ReviewsResponse>> createReview(
            @PathVariable Long courseId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        if (courseId == null || courseId <= 0) {
            throw new ValidationException("courseId", "ID khóa học phải là số dương");
        }
        ReviewsResponse reviewResponse = courseService.createReview(courseId, request);
        ApiResponse<ReviewsResponse> response = ApiResponse.success("Gửi đánh giá/bình luận thành công", reviewResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
