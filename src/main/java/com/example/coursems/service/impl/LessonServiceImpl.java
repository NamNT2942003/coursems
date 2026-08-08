package com.example.coursems.service.impl;

import com.example.coursems.dto.request.LessonStatusUpdateRequest;
import com.example.coursems.dto.request.LessonUpdateRequest;
import com.example.coursems.dto.response.LessonDetailResponse;
import com.example.coursems.dto.response.LessonPreviewResponse;
import com.example.coursems.entities.*;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.mapper.LessonMapper;
import com.example.coursems.repository.CourseRepository;
import com.example.coursems.repository.EnrollmentRepository;
import com.example.coursems.repository.LessonRepository;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class LessonServiceImpl implements LessonService {
    @Autowired
    LessonRepository lessonRepository;
    @Autowired
    CourseRepository courseRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    EnrollmentRepository enrollmentRepository;

    @Override
    public LessonDetailResponse getLessonDetail(Long lessonId) {
        // 1. Check xem lesson có tồn tại không
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));
        // 2. Check xem course có được publish không
        if (lesson.getCourse().getStatus() != CourseStatus.PUBLISHED) {
            throw new BusinessException("Khóa học chưa được xuất bản");
        }
        // 3. Check xem lesson có được publish không
        if (!lesson.getIsPublished()) {
            throw new BusinessException("Bài học chưa được xuất bản");
        }
        return LessonMapper.mapToDetailResponse(lesson);
    }

    @Override
    public LessonDetailResponse updateLesson(Long lessonId, LessonUpdateRequest request) {
        // 1. Check tồn tại bài học
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));

        Course course = lesson.getCourse();
        //2. CHeck người phụ trách
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !course.getTeacher().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("teacherId: " + course.getTeacher().getUserId(), "Bạn không phải là giảng viên phụ trách khóa học này");
        }

        // 3. Check trạng thái khóa học
        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể sửa bài học vì khóa học đã bị lưu trữ (ARCHIVED).");
        }
        // 4. Check trùng lặp thứ tự bài học (orderIndex)
        if (!lesson.getOrderIndex().equals(request.getOrderIndex())) {
            boolean isOrderIndexExists = lessonRepository.existsByCourse_CourseIdAndOrderIndex(
                    course.getCourseId(),
                    request.getOrderIndex()
            );

            if (isOrderIndexExists) {
                throw new BusinessException("orderIndex", "Thứ tự bài học " + request.getOrderIndex() + " đã tồn tại trong khóa học này.");
            }
        }
        LessonMapper.updateEntity(lesson, request);
        Lesson savedLesson = lessonRepository.save(lesson);
        return LessonMapper.mapToDetailResponse(savedLesson);
    }

    @Override
    public LessonDetailResponse updateLessonStatus(Long lessonId, LessonStatusUpdateRequest request) {
        // 1. Check tồn tại bài học
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));
        Course course = lesson.getCourse();
        // 2. Check người phụ trách
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !course.getTeacher().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("teacherId", "Bạn không phải là giảng viên phụ trách khóa học này");
        }
        // 3. Check trạng thái khóa học
        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể cập nhật trạng thái bài học vì khóa học đã bị lưu trữ (ARCHIVED).");
        }
        // 4. KIỂM TRA NGHIỆP VỤ (Business Rule): Chỉ check khi muốn BẬT (Publish) bài học
        if (request.getIsPublished()) {

            // Kiểm tra xem bài học đã có nội dung chưa?
            boolean hasNoVideo = (lesson.getContentUrl() == null || lesson.getContentUrl().trim().isEmpty());
            boolean hasNoText = (lesson.getTextContent() == null || lesson.getTextContent().trim().isEmpty());

            if (hasNoVideo && hasNoText) {
                throw new BusinessException("isPublished", "Không thể xuất bản (PUBLISH) bài học chưa có bất kỳ nội dung nào (thiếu Video và Text).");
            }
        }
        // 5. Cập nhật trạng thái hiển thị
        lesson.setIsPublished(request.getIsPublished());
        // 6. Lưu xuống Database và trả về
        Lesson savedLesson = lessonRepository.save(lesson);
        return LessonMapper.mapToDetailResponse(savedLesson);
    }

    @Override
    public void deleteLesson(Long lessonId) {
        // 1. Check tồn tại bài học
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));
        Course course = lesson.getCourse();
        // 2. Check người phụ trách
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !course.getTeacher().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("teacherId", "Bạn không phải là giảng viên phụ trách khóa học này");
        }
        // 3. Check trạng thái khóa học
        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new BusinessException("Không thể xóa bài học vì khóa học đã bị lưu trữ (ARCHIVED).");
        }
        // 4. Xóa bài học
        lessonRepository.delete(lesson);
    }

    @Override
    public LessonPreviewResponse getLessonContentPreview(Long lessonId) {
        // 1. Kiểm tra bài học tồn tại
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học với ID: " + lessonId));

        Course course = lesson.getCourse();

        // 2. Lấy thông tin người dùng hiện tại
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        boolean isTeacherOwner = currentUser.getRole() == Role.TEACHER
                && course.getTeacher() != null
                && course.getTeacher().getUserId().equals(currentUser.getUserId());

        // 3. Nếu là STUDENT, kiểm tra đã đăng ký khóa học chưa
        if (!isAdmin && !isTeacherOwner) {
            boolean isEnrolled = enrollmentRepository.existsByStudent_UserIdAndCourse_CourseId(
                    currentUser.getUserId(), course.getCourseId());
            if (!isEnrolled) {
                throw new AccessDeniedException("Bạn chưa đăng ký khóa học này nên không thể xem trước bài học");
            }
        }

        // 4. Nếu bài học chưa được xuất bản, chỉ ADMIN hoặc TEACHER phụ trách mới xem được
        if (!lesson.getIsPublished()) {
            if (!isAdmin && !isTeacherOwner) {
                throw new BusinessException("Bài học chưa được xuất bản");
            }
        }

        // 5. Trả về nội dung xem trước
        return LessonMapper.mapToPreviewResponse(lesson);
    }
}

