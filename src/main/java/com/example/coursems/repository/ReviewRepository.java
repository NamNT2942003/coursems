package com.example.coursems.repository;

import com.example.coursems.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByStudent_UserId(Long userId);
    void deleteByStudent_UserId(Long userId);
    void deleteByCourse_CourseId(Long courseId);
}
