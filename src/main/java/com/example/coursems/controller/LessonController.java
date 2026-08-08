package com.example.coursems.controller;

import com.example.coursems.dto.request.LessonStatusUpdateRequest;
import com.example.coursems.dto.request.LessonUpdateRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonPreviewResponse;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {
    @Autowired
    LessonService lessonService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{lessonId}")
    public ResponseEntity<ApiResponse<LessonDetailResponse>> getLessonDetail(@PathVariable Long lessonId) {
        LessonDetailResponse lessonDetail = lessonService.getLessonDetail(lessonId);
        ApiResponse<LessonDetailResponse> response = ApiResponse.success(
                "Lấy chi tiết bài học thành công",
                lessonDetail);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PutMapping("/{lessonId}")
    public ResponseEntity<ApiResponse<LessonDetailResponse>> updateLesson(
            @PathVariable Long lessonId,
            @Valid @RequestBody LessonUpdateRequest request) {
        LessonDetailResponse lessonDetail = lessonService.updateLesson(lessonId, request);
        ApiResponse<LessonDetailResponse> response = ApiResponse.success(
                "Cập nhật bài học thành công",
                lessonDetail);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PutMapping("/{lessonId}/publish")
    public ResponseEntity<ApiResponse<LessonDetailResponse>> updateLessonStatus(
            @PathVariable Long lessonId,
            @Valid @RequestBody LessonStatusUpdateRequest request) {
        LessonDetailResponse lessonDetail = lessonService.updateLessonStatus(lessonId, request);
        ApiResponse<LessonDetailResponse> response = ApiResponse.success(
                "Cập nhật trạng thái bài học thành công",
                lessonDetail);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @DeleteMapping("/{lessonId}")
    public ResponseEntity<ApiResponse<Void>> deleteLesson(@PathVariable Long lessonId) {
        lessonService.deleteLesson(lessonId);
        ApiResponse<Void> response = ApiResponse.success(
                "Xóa bài học thành công lesson " + lessonId,
                null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{lessonId}/content_preview")
    public ResponseEntity<ApiResponse<LessonPreviewResponse>> getLessonContentPreview(@PathVariable Long lessonId) {
        if (lessonId == null || lessonId <= 0) {
            throw new ValidationException("lessonId", "ID bài học phải là số dương");
        }
        LessonPreviewResponse previewResponse = lessonService.getLessonContentPreview(lessonId);
        ApiResponse<LessonPreviewResponse> response = ApiResponse.success(
                "Lấy nội dung xem trước bài học thành công",
                previewResponse);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
