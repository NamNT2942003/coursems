package com.example.coursems.repository;

import com.example.coursems.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    void deleteByUser_UserId(Long userId);
}
