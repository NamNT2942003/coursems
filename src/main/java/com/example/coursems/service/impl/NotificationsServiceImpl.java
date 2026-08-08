package com.example.coursems.service.impl;

import com.example.coursems.dto.request.NotificationCreateRequest;
import com.example.coursems.dto.response.NotificationResponse;
import com.example.coursems.entities.Notification;
import com.example.coursems.entities.User;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.mapper.NotificationMapper;
import com.example.coursems.repository.NotificationRepository;
import com.example.coursems.repository.UserRepository;
import com.example.coursems.service.NotificationsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationsServiceImpl implements NotificationsService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<NotificationResponse> getMyNotifications() {
        // 1. Kiểm tra xác thực người dùng
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Bạn cần đăng nhập để xem danh sách thông báo");
        }

        // 2. Lấy username và tìm user trong DB
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng hiện tại với username: " + currentUsername));

        // 3. Kiểm tra trạng thái tài khoản
        if (Boolean.FALSE.equals(currentUser.getIsActive())) {
            throw new BusinessException("Tài khoản của bạn đã bị vô hiệu hóa");
        }

        // 4. Lấy danh sách thông báo
        List<Notification> notifications = notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(currentUser.getUserId());
        if (notifications == null || notifications.isEmpty()) {
            return List.of();
        }

        // 5. Ánh xạ sang DTO
        return notifications.stream()
                .map(NotificationMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        if (notificationId == null || notificationId <= 0) {
            throw new ValidationException("notificationId", "ID thông báo phải là số dương");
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

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo với ID: " + notificationId));

        // Kiểm tra quyền sở hữu thông báo
        if (!notification.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền đánh dấu đã đọc thông báo của người dùng khác");
        }

        if (Boolean.FALSE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification = notificationRepository.save(notification);
        }

        return NotificationMapper.mapToResponse(notification);
    }

    @Override
    @Transactional
    public NotificationResponse createNotification(NotificationCreateRequest request) {
        if (request == null) {
            throw new ValidationException("request", "Dữ liệu tạo thông báo không được để trống");
        }

        User recipient = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng nhận thông báo với ID: " + request.getUserId()));

        if (Boolean.FALSE.equals(recipient.getIsActive())) {
            throw new BusinessException("userId", "Tài khoản người dùng nhận thông báo đã bị vô hiệu hóa");
        }

        Notification notification = NotificationMapper.mapToEntity(request, recipient);
        Notification savedNotification = notificationRepository.save(notification);

        return NotificationMapper.mapToResponse(savedNotification);
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo với ID: " + notificationId));

        notificationRepository.delete(notification);
    }
}
