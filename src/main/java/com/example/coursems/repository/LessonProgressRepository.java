package com.example.coursems.repository;

import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    void deleteByEnrollmentIn(List<Enrollment> enrollments);
    @Query("SELECT lp FROM LessonProgress lp " +
            "JOIN FETCH lp.lesson l " +
            "WHERE lp.enrollment.enrollmentId = :enrollmentId " +
            "ORDER BY l.orderIndex ASC")
    List<LessonProgress> findProgressByEnrollmentId(@Param("enrollmentId") Long enrollmentId);

    // Tìm tiến độ của một bài học cụ thể
    Optional<LessonProgress> findByEnrollment_EnrollmentIdAndLesson_LessonId(Long enrollmentId, Long lessonId);

    // Đếm số bài học đã hoàn thành và vẫn đang được xuất bản
    @Query("SELECT COUNT(lp) FROM LessonProgress lp " +
            "JOIN lp.lesson l " +
            "WHERE lp.enrollment.enrollmentId = :enrollmentId " +
            "AND lp.isCompleted = true " +
            "AND l.isPublished = true")
    long countCompletedLessonsByEnrollmentId(@Param("enrollmentId") Long enrollmentId);
}
