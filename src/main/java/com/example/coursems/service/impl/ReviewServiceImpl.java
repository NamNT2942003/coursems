package com.example.coursems.service.impl;

import com.example.coursems.dto.request.ReviewUpdateRequest;
import com.example.coursems.dto.response.ReviewsResponse;
import com.example.coursems.entities.CourseStatus;
import com.example.coursems.entities.Review;
import com.example.coursems.entities.Role;
import com.example.coursems.entities.User;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.mapper.ReviewMapper;
import com.example.coursems.repository.ReviewRepository;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public ReviewsResponse updateReview(Long reviewId, ReviewUpdateRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng hiện tại"));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá với ID: " + reviewId));

        if (review.getCourse() != null && review.getCourse().getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể cập nhật đánh giá cho khóa học đã bị lưu trữ (ARCHIVED)");
        }

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        boolean isOwner = review.getStudent() != null 
                && review.getStudent().getUserId().equals(currentUser.getUserId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền cập nhật đánh giá này");
        }

        ReviewMapper.updateEntity(review, request);
        Review updatedReview = reviewRepository.save(review);

        return ReviewMapper.mapToResponse(updatedReview);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng hiện tại"));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá với ID: " + reviewId));

        if (review.getCourse() != null && review.getCourse().getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể xóa đánh giá vì khóa học đã bị lưu trữ (ARCHIVED)");
        }

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        boolean isOwner = review.getStudent() != null 
                && review.getStudent().getUserId().equals(currentUser.getUserId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền xóa đánh giá này");
        }

        reviewRepository.delete(review);
    }
}
