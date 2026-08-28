package com.oceanhazard.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class NotificationDto {

    @Data
    public static class NotificationResponse {
        private Long id;
        private Long reportId;
        private String title;
        private String message;
        private boolean isRead;
        private LocalDateTime createdAt;
    }
}
