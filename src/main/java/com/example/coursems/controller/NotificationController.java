package com.example.coursems.controller;

import com.example.coursems.dto.request.NotificationCreateRequest;
import com.example.coursems.dto.response.ApiResponse;
import com.example.coursems.dto.response.NotificationResponse;
import com.example.coursems.exception.ValidationException;
import com.example.coursems.service.NotificationsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @Autowired
    private NotificationsService notificationsService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications() {
        List<NotificationResponse> notifications = notificationsService.getMyNotifications();
        ApiResponse<List<NotificationResponse>> response = ApiResponse.success(
                "Lấy danh sách thông báo thành công",
                notifications);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markNotificationAsRead(
            @PathVariable Long notificationId
    ) {
        if (notificationId == null || notificationId <= 0) {
            throw new ValidationException("notificationId", "ID thông báo phải là số dương");
        }
        NotificationResponse updatedNotification = notificationsService.markAsRead(notificationId);
        ApiResponse<NotificationResponse> response = ApiResponse.success(
                "Đánh dấu thông báo đã đọc thành công",
                updatedNotification);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(
            @Valid @RequestBody NotificationCreateRequest request
    ) {
        NotificationResponse newNotification = notificationsService.createNotification(request);
        ApiResponse<NotificationResponse> response = ApiResponse.success(
                "Tạo thông báo thành công",
                newNotification);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Long notificationId) {
        if (notificationId == null || notificationId <= 0) {
            throw new ValidationException("notificationId", "ID thông báo phải là số dương");
        }
        notificationsService.deleteNotification(notificationId);
        ApiResponse<Void> response = ApiResponse.success(
                "Xóa thông báo " + notificationId + " thành công",
                null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
