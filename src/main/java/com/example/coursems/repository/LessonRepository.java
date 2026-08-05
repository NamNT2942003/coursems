package com.example.coursems.repository;

import com.example.coursems.entities.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(Long courseId);
    void deleteByCourse_CourseId(Long courseId);
}

