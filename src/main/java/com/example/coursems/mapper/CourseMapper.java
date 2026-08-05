package com.example.coursems.mapper;

import com.example.coursems.dto.request.CourseCreateRequest;
import com.example.coursems.dto.request.CourseUpdateRequest;
import com.example.coursems.dto.response.CourseDetailResponse;
import com.example.coursems.dto.response.CourseResponse;
import com.example.coursems.dto.response.LessonResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.CourseStatus;
import com.example.coursems.entities.User;

import java.util.List;

public class CourseMapper {
    public static CourseResponse mapToResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .teacherId(course.getTeacher().getUserId())
                .teacherName(course.getTeacher().getFullName())
                .price(course.getPrice())
                .durationHours(course.getDurationHours())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
    public static CourseDetailResponse mapToDetailResponse(Course course, List<LessonResponse> lessons) {
        return CourseDetailResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .teacherId(course.getTeacher().getUserId())
                .teacherName(course.getTeacher().getFullName())
                .price(course.getPrice())
                .durationHours(course.getDurationHours())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .lessons(lessons)
                .build();
    }
    public static Course mapToEntity(CourseCreateRequest request, User teacher) {
        return Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .teacher(teacher)
                .price(request.getPrice())
                .durationHours(request.getDurationHours())
                .status(CourseStatus.DRAFT)
                .build();
    }
    public static void updateEntity(Course course, CourseUpdateRequest request, User teacher) {
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDurationHours(request.getDurationHours());
        if (teacher != null) {
            course.setTeacher(teacher);
        }
    }
}
