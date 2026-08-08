package com.example.coursems.mapper;

import com.example.coursems.dto.request.NotificationCreateRequest;
import com.example.coursems.dto.response.NotificationResponse;
import com.example.coursems.entities.Notification;
import com.example.coursems.entities.User;

public class NotificationMapper {

    public static NotificationResponse mapToResponse(Notification notification) {
        if (notification == null) {
            return null;
        }
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .message(notification.getMessage())
                .type(notification.getType())
                .targetUrl(notification.getTargetUrl())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public static Notification mapToEntity(NotificationCreateRequest request, User user) {
        if (request == null) {
            return null;
        }
        return Notification.builder()
                .user(user)
                .message(request.getMessage())
                .type(request.getType() != null && !request.getType().trim().isEmpty() ? request.getType() : "SYSTEM")
                .targetUrl(request.getTargetUrl())
                .isRead(false)
                .build();
    }
}
