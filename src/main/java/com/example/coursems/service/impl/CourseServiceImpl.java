package com.example.coursems.service.impl;

import com.example.coursems.dto.request.CourseCreateRequest;
import com.example.coursems.dto.request.CourseStatusUpdateRequest;
import com.example.coursems.dto.request.CourseUpdateRequest;
import com.example.coursems.dto.request.LessonCreateRequest;
import com.example.coursems.dto.request.ReviewCreateRequest;
import com.example.coursems.dto.response.CourseDetailResponse;
import com.example.coursems.dto.response.CourseResponse;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonResponse;
import com.example.coursems.dto.response.ReviewsResponse;
import com.example.coursems.entities.*;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.mapper.CourseMapper;
import com.example.coursems.mapper.LessonMapper;
import com.example.coursems.mapper.ReviewMapper;
import com.example.coursems.repository.*;
import com.example.coursems.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private LessonRepository lessonRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private ReviewRepository reviewRepository;


    @Override

    public List<CourseResponse> getAllCourses(String status) {
        CourseStatus courseStatusEnum = null;

        if (status != null && !status.trim().isEmpty()) {
            try {
                courseStatusEnum = CourseStatus.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ValidationException("status",
                        "Trạng thái khóa học không hợp lệ. Chỉ chấp nhận: "
                                + Arrays.stream(CourseStatus.values())
                                .map(Enum::name)
                                .collect(Collectors.joining(", ")));
            }
        }

        List<Course> courses;
        if (courseStatusEnum != null) {
            courses = courseRepository.findByStatus(courseStatusEnum);
        } else {
            courses = courseRepository.findAll();
        }

        return courses.stream()
                .map(CourseMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    public CourseDetailResponse getCourseDetail(Long courseId) {
        // 1. Tìm khóa học
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));
        // 2. Lấy danh sách bài học ĐÃ PUBLISHED từ DB
        List<Lesson> publishedLessons = lessonRepository.findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(courseId);

        // 3. Map danh sách Entity -> DTO bằng LessonMapper
        List<LessonResponse> lessonResponses = publishedLessons.stream()
                .map(LessonMapper::mapToResponse)
                .collect(Collectors.toList());

        return CourseMapper.mapToDetailResponse(course, lessonResponses);
    }


    public CourseResponse createCourse(CourseCreateRequest request) {
        // 1. Tìm người dùng (Giảng viên) theo ID
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + request.getTeacherId()));

        // 2. User phải là TEACHER và tài khoản đang hoạt động
        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("teacherId", "Người dùng được chỉ định không phải là Giáo viên (TEACHER)");
        }
        if (!teacher.getIsActive()) {
            throw new BusinessException("Tài khoản của Giáo viên này đã bị vô hiệu hóa");
        }
        // 3. Map từ DTO Request sang Entity thông qua Mapper
        Course course = CourseMapper.mapToEntity(request, teacher);

        Course savedCourse = courseRepository.save(course);

        return CourseMapper.mapToResponse(savedCourse);
    }

    public CourseResponse updateCourse(Long courseId, CourseUpdateRequest request) {
        // 1. Tìm khóa học cần cập nhật
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));

        User teacher = null;

        if (!course.getTeacher().getUserId().equals(request.getTeacherId())) {

            teacher = userRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + request.getTeacherId()));
            if (teacher.getRole() != Role.TEACHER) {
                throw new BusinessException("teacherId", "Người dùng được chỉ định không phải là Giáo viên (TEACHER)");
            }
            if (!teacher.getIsActive()) {
                throw new BusinessException("teacherId", "Tài khoản của Giáo viên này đã bị vô hiệu hóa");
            }
        }
        CourseMapper.updateEntity(course, request, teacher);
        Course updatedCourse = courseRepository.save(course);
        return CourseMapper.mapToResponse(updatedCourse);
    }

    public CourseResponse updateCourseStatus(Long courseId, CourseStatusUpdateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));

        CourseStatus statusEnum;
        try {
            statusEnum = CourseStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("status",
                    "Trạng thái không hợp lệ. Chỉ chấp nhận: "
                            + Arrays.stream(CourseStatus.values())
                            .map(Enum::name)
                            .collect(Collectors.joining(", ")));
        }

        // Chặn chuyển trạng thái khỏi PUBLISHED nếu khóa học đang có học viên ENROLLED
        if (statusEnum != CourseStatus.PUBLISHED && 
            enrollmentRepository.existsByCourse_CourseIdAndStatus(courseId, EnrollmentStatus.ENROLLED)) {
            throw new BusinessException("Không thể chuyển trạng thái khóa học sang " + statusEnum + " khi đang có học viên theo học.");
        }

        course.setStatus(statusEnum);
        Course updatedCourse = courseRepository.save(course);
        return CourseMapper.mapToResponse(updatedCourse);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        // 1. Kiểm tra khóa học tồn tại
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));
        // 2. Chặn xóa nếu còn học viên đang ENROLLED
        if (enrollmentRepository.existsByCourse_CourseIdAndStatus(courseId, EnrollmentStatus.ENROLLED)) {
            throw new BusinessException("Không thể xóa khóa học đang có học viên theo học. Hãy đợi học viên hoàn thành hoặc xóa các enrollment trước");
        }
        // 3. Lấy tất cả enrollment (COMPLETED/DROPPED)
        List<Enrollment> enrollments = enrollmentRepository.findByCourse_CourseId(courseId);
        // 4. Xóa LessonProgress của các enrollment đó
        if (!enrollments.isEmpty()) {
            lessonProgressRepository.deleteByEnrollmentIn(enrollments);
            enrollmentRepository.deleteAll(enrollments);
        }
        // 5. Xóa Review
        reviewRepository.deleteByCourse_CourseId(courseId);
        // 6. Xóa Lesson (LessonProgress đã được xóa ở bước 4)
        lessonRepository.deleteByCourse_CourseId(courseId);
        // 7. Xóa Course
        courseRepository.delete(course);
    }

    @Override
    public List<LessonResponse> getLessonsByCourseId(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));

        return lessonRepository.findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(courseId).stream()
                .map(LessonMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public LessonDetailResponse addLessonToCourse(Long courseId, LessonCreateRequest request) { // Sửa tham số truyền vào
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));
        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể thêm bài học vào khóa học đã bị lưu trữ (ARCHIVED).");
        }

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !course.getTeacher().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("TeacherID"+course.getTeacher().getUserId(), "Bạn không phải là giảng viên phụ trách khóa học này");
        }

        boolean isOrderIndexExists = lessonRepository.existsByCourse_CourseIdAndOrderIndex(courseId, request.getOrderIndex());
        if (isOrderIndexExists) {
            throw new BusinessException("orderIndex", "Thứ tự bài học " + request.getOrderIndex() + " đã tồn tại trong khóa học này.");
        }


        Lesson newLesson = LessonMapper.mapToEntity(request, course);
        Lesson savedLesson = lessonRepository.save(newLesson);

        return LessonMapper.mapToDetailResponse(savedLesson);
    }

    @Override
    public List<CourseResponse> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ValidationException("search", "Từ khóa tìm kiếm không được để trống");
        }
        String searchTerm = keyword.trim();
        List<Course> courses = courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(searchTerm, searchTerm);
        return courses.stream()
                .map(CourseMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponse> getCoursesByTeacherId(Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + teacherId));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("teacherId", "Người dùng được chỉ định không phải là Giáo viên (TEACHER)");
        }

        List<Course> courses = courseRepository.findByTeacher_UserId(teacherId);
        return courses.stream()
                .map(CourseMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponse> getCoursesByStatus(CourseStatus status) {

        if (status == null) {
            throw new ValidationException("status", "Trạng thái khóa học không được để trống");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Bạn cần đăng nhập để thực hiện thao tác này");
        }
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng hiện tại với username: " + currentUsername));

        if (Boolean.FALSE.equals(currentUser.getIsActive())) {
            throw new BusinessException("Tài khoản của bạn đã bị vô hiệu hóa");
        }
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isAdmin && status != CourseStatus.PUBLISHED) {
            throw new AccessDeniedException("Học viên và Giảng viên chỉ có quyền xem các khóa học ở trạng thái PUBLISHED");
        }
        List<Course> courses = courseRepository.findByStatus(status);
        return courses.stream()
                .map(CourseMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReviewsResponse> getReviewsByCourseId(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));

        return reviewRepository.findByCourse_CourseId(courseId).stream()
                .map(ReviewMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReviewsResponse createReview(Long courseId, ReviewCreateRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng hiện tại"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học với ID: " + courseId));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new BusinessException("Chỉ có thể gửi đánh giá cho khóa học ở trạng thái PUBLISHED");
        }

        boolean isEnrolled = enrollmentRepository.existsByStudent_UserIdAndCourse_CourseId(currentUser.getUserId(), courseId);
        if (!isEnrolled) {
            throw new BusinessException("Bạn chưa đăng ký khóa học này nên không thể gửi đánh giá");
        }

        boolean hasReviewed = reviewRepository.existsByCourse_CourseIdAndStudent_UserId(courseId, currentUser.getUserId());
        if (hasReviewed) {
            throw new BusinessException("Bạn đã gửi đánh giá cho khóa học này rồi");
        }

        Review review = ReviewMapper.mapToEntity(request, course, currentUser);
        Review savedReview = reviewRepository.save(review);

        return ReviewMapper.mapToResponse(savedReview);
    }
}
