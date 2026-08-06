package com.example.coursems.service.impl;


import com.example.coursems.dto.request.EnrollmentRequest;
import com.example.coursems.dto.response.EnrollmentDetailResponse;
import com.example.coursems.dto.response.EnrollmentResponse;
import com.example.coursems.dto.response.LessonProgressResponse;
import com.example.coursems.entities.*;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.DuplicateResourceException;
import com.example.coursems.exception.JWTException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.mapper.EnrollmentMapper;
import com.example.coursems.repository.CourseRepository;
import com.example.coursems.repository.EnrollmentRepository;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.security.jwt.JWTProvider;
import com.example.coursems.service.EnrollmentsService;
import com.example.coursems.repository.LessonProgressRepository;
import com.example.coursems.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentsServiceImpl implements EnrollmentsService {
    @Autowired
    private EnrollmentRepository  enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private JWTProvider jwtProvider;

    @Override
    public List<EnrollmentResponse> getMyEnrollments() {
        // Lấy thẳng username từ Security Context (đã được Filter cấu hình sẵn)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new JWTException("Không tìm thấy thông tin người dùng từ token");
        }
        String username = authentication.getName();
        return enrollmentRepository.findEnrollmentsByStudentUsername(username)
                .stream()
                .map(EnrollmentMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EnrollmentResponse enrollInCourse(EnrollmentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new JWTException("Không tìm thấy thông tin người dùng từ token");
        }
        String username = authentication.getName();
        // 1. Lấy thực thể User (Học viên) từ token
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với username: " + username));
        // 2. Kiểm tra khóa học tồn tại
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + request.getCourseId()));
        // 3. Chỉ cho phép đăng ký nếu khóa học đã PUBLISHED
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new BusinessException("Khóa học chưa được xuất bản, không thể đăng ký.");
        }
        // 4. Kiểm tra đăng ký trùng lặp
        if (enrollmentRepository.existsByStudent_UserIdAndCourse_CourseId(student.getUserId(), course.getCourseId())) {
            throw new DuplicateResourceException("Bạn đã đăng ký khóa học này rồi.");
        }
        // 5. Tạo mới thực thể Enrollment
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ENROLLED)
                .progressPercentage(BigDecimal.ZERO)
                .build();
        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        // 6. Tạo sẵn LessonProgress cho tất cả bài học PUBLISHED (isCompleted = false)
        List<Lesson> publishedLessons = lessonRepository
                .findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(course.getCourseId());

        List<LessonProgress> initialProgressList = publishedLessons.stream()
                .map(lesson -> LessonProgress.builder()
                        .enrollment(savedEnrollment)
                        .lesson(lesson)
                        .isCompleted(false)
                        .build())
                .collect(Collectors.toList());

        lessonProgressRepository.saveAll(initialProgressList);

        // 7. Map sang EnrollmentResponse
        return EnrollmentMapper.mapToResponse(savedEnrollment);
    }

    @Override
    public EnrollmentDetailResponse getEnrollmentDetail(Long enrollmentId) {
        // 1. Kiểm tra thông tin người dùng từ Token
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new JWTException("Không tìm thấy thông tin người dùng từ token");
        }
        String username = authentication.getName();

        // 2. Tìm thông tin đăng ký (Enrollment)
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin đăng ký với ID: " + enrollmentId));

        // 3. Kiểm tra quyền sở hữu (Học viên chỉ được xem chi tiết đăng ký của chính mình)
        boolean isAdminOrTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TEACHER"));

        if (!isAdminOrTeacher && !enrollment.getStudent().getUsername().equals(username)) {
            throw new AccessDeniedException("Bạn không có quyền xem thông tin đăng ký này");
        }

        // 4. Lấy danh sách tiến độ bài học của khóa học đó
        List<LessonProgress> progressList = lessonProgressRepository.findProgressByEnrollmentId(enrollmentId);

        // 5. Map sang EnrollmentDetailResponse và trả về
        return EnrollmentMapper.mapToDetailResponse(enrollment, progressList);
    }
    @Override
    public EnrollmentDetailResponse completeLesson(Long enrollmentId, Long lessonId) {
        // 1. Kiểm tra thông tin người dùng từ Token
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new JWTException("Không tìm thấy thông tin người dùng từ token");
        }
        String username = authentication.getName();

        // 2. Tìm thông tin đăng ký (Enrollment)
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin đăng ký với ID: " + enrollmentId));

        // 3. Kiểm tra quyền sở hữu
        boolean isAdminOrTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TEACHER"));

        if (!isAdminOrTeacher && !enrollment.getStudent().getUsername().equals(username)) {
            throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này");
        }

        // 4. Kiểm tra trạng thái của Enrollment (đã DROPPED thì không cho học)
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new BusinessException("Không thể hoàn thành bài học vì bạn đã hủy đăng ký khóa học này.");
        }

        // 5. Kiểm tra trạng thái của Khóa học
        if (enrollment.getCourse().getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể hoàn thành bài học vì khóa học đã bị lưu trữ (ARCHIVED).");
        }

        // 6. Kiểm tra khóa học có bài học nào đang PUBLISHED không (phòng trường hợp 0 bài)
        long totalPublishedLessons = lessonRepository.countByCourse_CourseIdAndIsPublishedTrue(
                enrollment.getCourse().getCourseId());
        if (totalPublishedLessons == 0) {
            throw new BusinessException("Khóa học này hiện chưa có bài học nào được xuất bản.");
        }

        // 7. Tìm bài học theo ID
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));

        // 8. Kiểm tra bài học có thuộc về đúng khóa học của Enrollment này không (chống gửi sai lessonId)
        if (!lesson.getCourse().getCourseId().equals(enrollment.getCourse().getCourseId())) {
            throw new BusinessException("lessonId",
                    "Bài học ID " + lessonId + " không thuộc về khóa học ID " + enrollment.getCourse().getCourseId() + " mà bạn đã đăng ký.");
        }

        // 9. Kiểm tra bài học có đang được PUBLISHED không
        if (!Boolean.TRUE.equals(lesson.getIsPublished())) {
            throw new BusinessException("Bài học này chưa được xuất bản hoặc đã bị ẩn.");
        }

        // 10. Tìm hoặc khởi tạo LessonProgress
        LessonProgress progress = lessonProgressRepository.findByEnrollment_EnrollmentIdAndLesson_LessonId(enrollmentId, lessonId)
                .orElseGet(() -> LessonProgress.builder()
                        .enrollment(enrollment)
                        .lesson(lesson)
                        .isCompleted(false)
                        .build());

        // 11. Kiểm tra nếu bài học đã hoàn thành trước đó rồi
        if (Boolean.TRUE.equals(progress.getIsCompleted())) {
            throw new BusinessException("Bài học này đã được hoàn thành trước đó.");
        }

        // 12. Cập nhật tiến độ bài học
        progress.setIsCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        lessonProgressRepository.save(progress);

        // 13. Cập nhật tiến độ tổng thể của Enrollment
        long completedLessons = lessonProgressRepository.countCompletedLessonsByEnrollmentId(enrollmentId);

        // Đảm bảo completedLessons không vượt quá totalPublishedLessons
        long validCompletedCount = Math.min(completedLessons, totalPublishedLessons);

        BigDecimal progressPercentage = BigDecimal.valueOf(validCompletedCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalPublishedLessons), 2, RoundingMode.HALF_UP);

        // Giới hạn max là 100%
        if (progressPercentage.compareTo(new BigDecimal("100.00")) > 0) {
            progressPercentage = new BigDecimal("100.00");
        }

        enrollment.setProgressPercentage(progressPercentage);

        // 14. Nếu đã hoàn thành 100% tất cả bài học
        if (validCompletedCount >= totalPublishedLessons) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            if (enrollment.getCompletionDate() == null) {
                enrollment.setCompletionDate(LocalDateTime.now());
            }
        }

        enrollmentRepository.save(enrollment);

        // 15. Lấy danh sách tiến độ tất cả bài học và trả về
        List<LessonProgress> progressList = lessonProgressRepository.findProgressByEnrollmentId(enrollmentId);
        return EnrollmentMapper.mapToDetailResponse(enrollment, progressList);
    }

}
