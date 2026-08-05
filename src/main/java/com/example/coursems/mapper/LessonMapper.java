package com.example.coursems.mapper;

import com.example.coursems.dto.response.LessonResponse;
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
}