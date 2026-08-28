package com.oceanhazard.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

public class CommentDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Comment cannot be empty")
        private String comment;
    }

    @Data
    public static class CommentResponse {
        private Long id;
        private Long reportId;
        private UserDto.UserResponse user;
        private String comment;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
