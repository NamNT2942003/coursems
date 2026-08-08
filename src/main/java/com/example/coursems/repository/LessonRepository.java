package com.example.coursems.repository;

import com.example.coursems.entities.Lesson;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(Long courseId);
    void deleteByCourse_CourseId(Long courseId);

    boolean existsByCourse_CourseIdAndOrderIndex(Long courseId, @NotNull(message = "Thứ tự bài học không được để trống") @Min(value = 1, message = "Thứ tự bài học (orderIndex) phải từ 1 trở lên") Integer orderIndex);

    long countByCourse_CourseIdAndIsPublishedTrue(Long courseId);
    long countByCourse_CourseId(Long courseId);
}
