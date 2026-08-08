package com.example.coursems.controller;

import com.example.coursems.dto.request.ReviewUpdateRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.ReviewsResponse;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewsResponse>> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewUpdateRequest request
    ) {
        if (reviewId == null || reviewId <= 0) {
            throw new ValidationException("reviewId", "ID đánh giá phải là số dương");
        }
        ReviewsResponse reviewResponse = reviewService.updateReview(reviewId, request);
        ApiResponse<ReviewsResponse> response = ApiResponse.success("Cập nhật đánh giá thành công", reviewResponse);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @PathVariable Long reviewId
    ) {
        if (reviewId == null || reviewId <= 0) {
            throw new ValidationException("reviewId", "ID đánh giá phải là số dương");
        }
        reviewService.deleteReview(reviewId);
        ApiResponse<Void> response = ApiResponse.success("Xóa đánh giá thành công", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
