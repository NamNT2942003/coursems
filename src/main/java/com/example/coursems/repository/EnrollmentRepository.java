package com.example.coursems.repository;

import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudent_UserId(Long userId);
    List<Enrollment> findByStudent_UserId(Long userId);
    List<Enrollment> findByCourse_CourseId(Long courseId);
    boolean existsByCourse_CourseIdAndStatus(Long courseId, EnrollmentStatus status);
}
