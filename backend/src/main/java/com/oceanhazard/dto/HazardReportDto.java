package com.oceanhazard.dto;

import com.oceanhazard.entity.HazardReport;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HazardReportDto {

    @Data
    public static class CreateRequest {
        @NotNull(message = "Category is required")
        private Long categoryId;

        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Description is required")
        private String description;

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
        private BigDecimal latitude;

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
        private BigDecimal longitude;

        private String locationName;

        @NotNull(message = "Severity is required")
        private HazardReport.Severity severity;

        @NotNull(message = "Observed date/time is required")
        private LocalDateTime observedAt;
    }

    @Data
    public static class UpdateRequest {
        private Long categoryId;
        private String title;
        private String description;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private String locationName;
        private HazardReport.Severity severity;
        private LocalDateTime observedAt;
    }

    @Data
    public static class ReportResponse {
        private Long id;
        private UserDto.UserResponse user;
        private CategoryDto.CategoryResponse category;
        private String title;
        private String description;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private String locationName;
        private HazardReport.Severity severity;
        private LocalDateTime observedAt;
        private HazardReport.Status status;
        private String imageUrl;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime verifiedAt;
        private UserDto.UserResponse verifiedBy;
        private long verificationCount;
        private boolean verifiedByCurrentUser;
    }

    @Data
    public static class StatusUpdateRequest {
        @NotNull
        private HazardReport.Status status;
        private String reason;
    }

    @Data
    public static class VerifyRequest {
        private boolean isVerified = true;
        private String comment;
    }
}
