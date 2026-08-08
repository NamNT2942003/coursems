package com.example.coursems.service;

import com.example.coursems.dto.request.CourseStatusUpdateRequest;
import com.example.coursems.dto.request.CourseCreateRequest;
import com.example.coursems.dto.request.CourseUpdateRequest;
import com.example.coursems.dto.request.LessonCreateRequest;
import com.example.coursems.dto.request.ReviewCreateRequest;
import com.example.coursems.dto.response.CourseDetailResponse;
import com.example.coursems.dto.response.CourseResponse;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonResponse;
import com.example.coursems.dto.response.ReviewsResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.CourseStatus;

import java.util.List;

public interface CourseService {
    List<CourseResponse> getAllCourses(String status);
    CourseDetailResponse getCourseDetail(Long courseId);
    CourseResponse createCourse(CourseCreateRequest request);
    CourseResponse updateCourse(Long courseId, CourseUpdateRequest request);
    CourseResponse updateCourseStatus(Long courseId, CourseStatusUpdateRequest request);
    void deleteCourse(Long courseId);
    List<LessonResponse> getLessonsByCourseId(Long courseId);

    LessonDetailResponse addLessonToCourse(Long courseId, LessonCreateRequest request);

    List<CourseResponse> searchCourses(String keyword);
    List<CourseResponse> getCoursesByTeacherId(Long teacherId);
    List<CourseResponse> getCoursesByStatus(CourseStatus status);
    List<ReviewsResponse> getReviewsByCourseId(Long courseId);
    ReviewsResponse createReview(Long courseId, ReviewCreateRequest request);
}

