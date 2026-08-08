package com.example.coursems.service.impl;

import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.StudentReportResponse;
import com.example.coursems.dto.response.TeacherCourseSummaryResponse;
import com.example.coursems.dto.response.TeacherOverviewReportResponse;
import com.example.coursems.dto.response.TopCourseResponse;
import com.example.coursems.entities.*;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.mapper.EnrollmentMapper;
import com.example.coursems.mapper.ReportMapper;
import com.example.coursems.repository.CourseRepository;
import com.example.coursems.repository.EnrollmentRepository;
import com.example.coursems.repository.LessonProgressRepository;
import com.example.coursems.repository.LessonRepository;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Override
    public List<TopCourseResponse> getTopCourses(int limit) {
        if (limit < 1) {
            throw new ValidationException("limit", "Số lượng giới hạn phải lớn hơn hoặc bằng 1");
        }
        if (limit > 100) {
            throw new ValidationException("limit", "Số lượng giới hạn không được vượt quá 100");
        }

        return courseRepository.findTopCourses(PageRequest.of(0, limit));
    }

    @Override
    public StudentReportResponse getStudentProgress(Long studentId) {
        if (studentId == null || studentId <= 0) {
            throw new ValidationException("studentId", "ID sinh viên phải là số dương");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + studentId));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("studentId", "Người dùng được chỉ định không phải là Sinh viên (STUDENT)");
        }

        List<Enrollment> enrollments = enrollmentRepository.findByStudent_UserId(studentId);

        List<EnrollmentDetailResponse> coursesProgress = enrollments.stream()
                .map(enrollment -> {
                    List<LessonProgress> progressList = lessonProgressRepository
                            .findProgressByEnrollmentId(enrollment.getEnrollmentId());
                    return EnrollmentMapper.mapToDetailResponse(enrollment, progressList);
                })
                .collect(Collectors.toList());

        int completedCount = (int) enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
                .count();

        return ReportMapper.mapToStudentReportResponse(student, completedCount, coursesProgress);
    }

    /**
     * Báo cáo thống kê tổng quan về danh sách các khóa học do một giảng viên phụ trách
     * 
     * @param teacherId ID của giảng viên
     * @return TeacherOverviewReportResponse chứa thống kê số lượng khóa học và số lượt học viên đăng ký
     */
    @Override
    public TeacherOverviewReportResponse getTeacherOverviewReport(Long teacherId) {
        // 1. Kiểm tra ID giảng viên hợp lệ (phải là số dương)
        if (teacherId == null || teacherId <= 0) {
            throw new ValidationException("teacherId", "ID giảng viên phải là số dương");
        }

        // 2. Tìm giảng viên trong CSDL, nếu không tồn tại -> Bắn lỗi 404 Not Found
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + teacherId));

        // 3. Kiểm tra vai trò người dùng (bắt buộc phải là TEACHER)
        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("teacherId", "Người dùng được chỉ định không phải là Giảng viên (TEACHER)");
        }

        // 4. Truy vấn danh sách tất cả các khóa học do giảng viên này giảng dạy
        List<Course> courses = courseRepository.findByTeacher_UserId(teacherId);

        // 5. Sử dụng ReportMapper để chuyển đổi từng khóa học sang DTO chi tiết tóm tắt (số bài học & số lượt đăng ký)
        List<TeacherCourseSummaryResponse> courseSummaries = courses.stream()
                .map(course -> {
                    long lessonCount = lessonRepository.countByCourse_CourseId(course.getCourseId());
                    long enrollmentCount = enrollmentRepository.countByCourse_CourseId(course.getCourseId());
                    return ReportMapper.mapToTeacherCourseSummaryResponse(course, lessonCount, enrollmentCount);
                })
                .collect(Collectors.toList());

        // 6. Chuyển giao dữ liệu cho ReportMapper để tổng hợp đếm số khóa học theo trạng thái và trả về DTO
        return ReportMapper.mapToTeacherOverviewReportResponse(teacher, courseSummaries);
    }
}
