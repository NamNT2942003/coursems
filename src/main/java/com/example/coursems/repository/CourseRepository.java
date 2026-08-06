package com.example.coursems.repository;

import com.example.coursems.entities.Course;
import com.example.coursems.entities.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByTeacher_UserId(Long userId);

    List<Course> findByStatus(CourseStatus status);
    List<Course> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    List<Course> findByTeacher_UserId(Long teacherId);
}
