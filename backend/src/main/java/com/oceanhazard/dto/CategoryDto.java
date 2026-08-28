package com.oceanhazard.dto;

import com.oceanhazard.entity.HazardReport;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

public class CategoryDto {

    @Data
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String description;
        private String icon;
        private HazardReport.Severity severityLevel;
        private boolean isActive;
    }

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Name is required")
        private String name;
        private String description;
        private String icon;
        private HazardReport.Severity severityLevel = HazardReport.Severity.MEDIUM;
    }
}
