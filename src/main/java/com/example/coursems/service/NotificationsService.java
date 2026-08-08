package com.example.coursems.service;

import com.example.coursems.dto.request.NotificationCreateRequest;
import com.example.coursems.dto.response.NotificationResponse;

import java.util.List;

public interface NotificationsService {
    List<NotificationResponse> getMyNotifications();
    NotificationResponse markAsRead(Long notificationId);
    NotificationResponse createNotification(NotificationCreateRequest request);
    void deleteNotification(Long notificationId);
}
