package com.example.coursems.service;

import com.example.coursems.dto.request.ReviewUpdateRequest;
import com.example.coursems.dto.response.ReviewsResponse;

public interface ReviewService {
    ReviewsResponse updateReview(Long reviewId, ReviewUpdateRequest request);
    void deleteReview(Long reviewId);
}
