package com.example.coursems.repository;

import com.example.coursems.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByStudent_UserId(Long userId);
    void deleteByStudent_UserId(Long userId);
    void deleteByCourse_CourseId(Long courseId);
    List<Review> findByCourse_CourseId(Long courseId);
    boolean existsByCourse_CourseIdAndStudent_UserId(Long courseId, Long userId);
}
