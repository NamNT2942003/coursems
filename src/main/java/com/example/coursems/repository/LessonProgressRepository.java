package com.example.coursems.repository;

import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    void deleteByEnrollmentIn(List<Enrollment> enrollments);
}
