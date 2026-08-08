package com.example.coursems.repository;

import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudent_UserId(Long userId);
    List<Enrollment> findByStudent_UserId(Long userId);
    List<Enrollment> findByCourse_CourseId(Long courseId);
    boolean existsByCourse_CourseIdAndStatus(Long courseId, EnrollmentStatus status);
    @Query("SELECT e FROM Enrollment e " +
            "JOIN FETCH e.course c " +
            "JOIN FETCH c.teacher t " +
            "WHERE e.student.username = :username " +
            "ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findEnrollmentsByStudentUsername(@Param("username") String username);
    boolean existsByStudent_UsernameAndCourse_CourseId(String username, Long courseId);

    boolean existsByStudent_UserIdAndCourse_CourseId(Long userId, Long courseId);
    long countByCourse_CourseId(Long courseId);
}
