package com.example.coursems.repository;

import com.example.coursems.dto.response.TopCourseResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.CourseStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByTeacher_UserId(Long userId);

    List<Course> findByStatus(CourseStatus status);
    List<Course> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    List<Course> findByTeacher_UserId(Long teacherId);

    @Query("SELECT c FROM Course c WHERE (:status IS NULL OR c.status = :status)")
    List<Course> findCoursesWithStatus(@Param("status") CourseStatus status);

    @Query("SELECT new com.example.coursems.dto.response.TopCourseResponse(" +
           "c.courseId, c.title, c.description, c.price, c.status, c.teacher.fullName, COUNT(e)) " +
           "FROM Course c LEFT JOIN Enrollment e ON e.course.courseId = c.courseId " +
           "GROUP BY c.courseId, c.title, c.description, c.price, c.status, c.teacher.fullName " +
           "ORDER BY COUNT(e) DESC")
    List<TopCourseResponse> findTopCourses(Pageable pageable);
}
