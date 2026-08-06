package com.example.coursems.mapper;

import com.example.coursems.dto.request.LessonCreateRequest;
import com.example.coursems.dto.request.LessonUpdateRequest;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.Lesson;

public class LessonMapper {
    public static LessonResponse mapToResponse(Lesson lesson) {
        return LessonResponse.builder()
                .lessonId(lesson.getLessonId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .createdAt(lesson.getCreatedAt())
                .build();
    }
    public static LessonDetailResponse mapToDetailResponse(Lesson lesson) {
        return LessonDetailResponse.builder()
                .lessonId(lesson.getLessonId())
                .courseId(lesson.getCourse().getCourseId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .build();
    }
    public static Lesson mapToEntity(LessonCreateRequest request, Course course) {
        return Lesson.builder()
                .title(request.getTitle())
                .contentUrl(request.getContentUrl())
                .textContent(request.getTextContent())
                .orderIndex(request.getOrderIndex())
                .course(course)
                .build();
    }
    public static void updateEntity(Lesson lesson, LessonUpdateRequest request) {
        lesson.setTitle(request.getTitle());
        lesson.setContentUrl(request.getContentUrl());
        lesson.setTextContent(request.getTextContent());
        lesson.setOrderIndex(request.getOrderIndex());
    }
}