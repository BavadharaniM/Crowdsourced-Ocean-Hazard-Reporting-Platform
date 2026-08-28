package com.oceanhazard.service;

import com.oceanhazard.dto.NotificationDto;
import com.oceanhazard.entity.HazardReport;
import com.oceanhazard.entity.Notification;
import com.oceanhazard.entity.User;
import com.oceanhazard.exception.ResourceNotFoundException;
import com.oceanhazard.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void createNotification(User user, HazardReport report, String title, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setReport(report);
        notification.setTitle(title);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    public Page<NotificationDto.NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToResponse);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    private NotificationDto.NotificationResponse mapToResponse(Notification n) {
        NotificationDto.NotificationResponse response = new NotificationDto.NotificationResponse();
        response.setId(n.getId());
        response.setReportId(n.getReport() != null ? n.getReport().getId() : null);
        response.setTitle(n.getTitle());
        response.setMessage(n.getMessage());
        response.setRead(n.isRead());
        response.setCreatedAt(n.getCreatedAt());
        return response;
    }
}
