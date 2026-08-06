package com.example.coursems.service;

import com.example.coursems.dto.request.EnrollmentRequest;
import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.EnrollmentResponse;
import com.example.coursems.dto.response.LessonProgressResponse;

import java.util.List;

public interface EnrollmentsService {
    List<EnrollmentResponse> getMyEnrollments();
    EnrollmentResponse enrollInCourse(EnrollmentRequest request);
    EnrollmentDetailResponse getEnrollmentDetail(Long enrollmentId);
    EnrollmentDetailResponse completeLesson(Long enrollmentId, Long lessonId);
}
