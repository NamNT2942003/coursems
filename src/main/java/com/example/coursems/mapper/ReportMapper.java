package com.example.coursems.mapper;

import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.StudentReportResponse;
import com.example.coursems.dto.response.TeacherCourseSummaryResponse;
import com.example.coursems.dto.response.TeacherOverviewReportResponse;
import com.example.coursems.entities.Course;
import com.example.coursems.entities.CourseStatus;
import com.example.coursems.entities.User;

import java.util.List;

public class ReportMapper {

    public static StudentReportResponse mapToStudentReportResponse(
            User student,
            int completedCoursesCount,
            List<EnrollmentDetailResponse> coursesProgress
    ) {
        if (student == null) {
            return null;
        }
        return StudentReportResponse.builder()
                .studentId(student.getUserId())
                .studentName(student.getFullName() != null ? student.getFullName() : student.getUsername())
                .email(student.getEmail())
                .totalEnrolledCourses(coursesProgress != null ? coursesProgress.size() : 0)
                .completedCoursesCount(completedCoursesCount)
                .coursesProgress(coursesProgress != null ? coursesProgress : List.of())
                .build();
    }

    public static TeacherCourseSummaryResponse mapToTeacherCourseSummaryResponse(
            Course course,
            long totalLessons,
            long totalEnrollments
    ) {
        if (course == null) {
            return null;
        }
        return TeacherCourseSummaryResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .price(course.getPrice())
                .status(course.getStatus())
                .totalLessons(totalLessons)
                .totalEnrollments(totalEnrollments)
                .createdAt(course.getCreatedAt())
                .build();
    }

    public static TeacherOverviewReportResponse mapToTeacherOverviewReportResponse(
            User teacher,
            List<TeacherCourseSummaryResponse> courseSummaries
    ) {
        if (teacher == null) {
            return null;
        }

        List<TeacherCourseSummaryResponse> list = courseSummaries != null ? courseSummaries : List.of();

        int publishedCount = 0;
        int draftCount = 0;
        int archivedCount = 0;
        long totalStudents = 0;

        for (TeacherCourseSummaryResponse c : list) {
            if (c.getStatus() == CourseStatus.PUBLISHED) {
                publishedCount++;
            } else if (c.getStatus() == CourseStatus.DRAFT) {
                draftCount++;
            } else if (c.getStatus() == CourseStatus.ARCHIVED) {
                archivedCount++;
            }

            if (c.getTotalEnrollments() != null) {
                totalStudents += c.getTotalEnrollments();
            }
        }

        return TeacherOverviewReportResponse.builder()
                .teacherId(teacher.getUserId())
                .teacherName(teacher.getFullName() != null ? teacher.getFullName() : teacher.getUsername())
                .email(teacher.getEmail())
                .totalCourses(list.size())
                .publishedCoursesCount(publishedCount)
                .draftCoursesCount(draftCount)
                .archivedCoursesCount(archivedCount)
                .totalStudentsEnrolled(totalStudents)
                .courses(list)
                .build();
    }
}
