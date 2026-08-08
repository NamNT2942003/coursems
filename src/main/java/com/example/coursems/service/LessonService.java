package com.example.coursems.service;

import com.example.coursems.dto.request.LessonStatusUpdateRequest;
import com.example.coursems.dto.request.LessonUpdateRequest;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonPreviewResponse;

public interface LessonService {
    LessonDetailResponse getLessonDetail(Long lessonId);
    LessonDetailResponse updateLesson(Long lessonId, LessonUpdateRequest request);
    LessonDetailResponse updateLessonStatus(Long lessonId, LessonStatusUpdateRequest request);
    void deleteLesson(Long lessonId);
    LessonPreviewResponse getLessonContentPreview(Long lessonId);
}
