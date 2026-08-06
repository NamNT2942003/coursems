package com.example.coursems.mapper;

import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.EnrollmentResponse;
import com.example.coursems.dto.response.LessonProgressResponse;
import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.LessonProgress;

import java.util.List;
import java.util.stream.Collectors;

public class EnrollmentMapper {
    public static EnrollmentResponse mapToResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .courseId(enrollment.getCourse().getCourseId())
                .courseTitle(enrollment.getCourse().getTitle())
                .teacherName(enrollment.getCourse().getTeacher().getUsername())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .status(enrollment.getStatus())
                .progressPercentage(enrollment.getProgressPercentage())
                .build();
    }

    public static LessonProgressResponse mapToLessonProgressResponse(LessonProgress progress) {
        return LessonProgressResponse.builder()
                .lessonId(progress.getLesson().getLessonId())
                .lessonTitle(progress.getLesson().getTitle())
                .orderIndex(progress.getLesson().getOrderIndex())
                .isCompleted(progress.getIsCompleted())
                .completedAt(progress.getCompletedAt())
                .lastAccessedAt(progress.getLastAccessedAt())
                .build();
    }

    public static EnrollmentDetailResponse mapToDetailResponse(Enrollment enrollment, List<LessonProgress> progressList) {
        List<LessonProgressResponse> lessonProgressResponses = progressList != null 
                ? progressList.stream()
                    .map(EnrollmentMapper::mapToLessonProgressResponse)
                    .collect(Collectors.toList()) 
                : List.of();

        return EnrollmentDetailResponse.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .courseId(enrollment.getCourse().getCourseId())
                .courseTitle(enrollment.getCourse().getTitle())
                .status(enrollment.getStatus())
                .progressPercentage(enrollment.getProgressPercentage())
                .lessonsProgress(lessonProgressResponses)
                .build();
    }
}

