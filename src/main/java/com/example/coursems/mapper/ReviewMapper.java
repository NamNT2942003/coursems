package com.example.coursems.mapper;

import com.example.coursems.dto.request.ReviewCreateRequest;
import com.example.coursems.dto.request.ReviewUpdateRequest;
import com.example.coursems.dto.response.ReviewsResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.Review;
import com.example.coursems.entities.User;

public class ReviewMapper {

    public static ReviewsResponse mapToResponse(Review review) {
        if (review == null) {
            return null;
        }
        return ReviewsResponse.builder()
                .reviewId(review.getReviewId())
                .courseId(review.getCourse() != null ? review.getCourse().getCourseId() : null)
                .studentId(review.getStudent() != null ? review.getStudent().getUserId() : null)
                .studentName(review.getStudent() != null ? review.getStudent().getFullName() : null)
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    public static Review mapToEntity(ReviewCreateRequest request, Course course, User student) {
        if (request == null) {
            return null;
        }
        return Review.builder()
                .course(course)
                .student(student)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
    }

    public static void updateEntity(Review review, ReviewUpdateRequest request) {
        if (review != null && request != null) {
            if (request.getRating() != null) {
                review.setRating(request.getRating());
            }
            review.setComment(request.getComment());
        }
    }
}
