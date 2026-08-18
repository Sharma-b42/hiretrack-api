package com.hiretrack.dto;

import com.hiretrack.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.time.LocalDateTime;

public class ApplicationDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotNull(message = "Company ID is required")
        private Long companyId;

        @NotBlank(message = "Role title is required")
        private String roleTitle;

        @PositiveOrZero(message = "CTC must be a positive number")
        private Double ctcOffered;

        private ApplicationStatus status;
        private String jobPortalUrl;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String companyName;
        private String roleTitle;
        private Double ctcOffered;
        private ApplicationStatus status;
        private String jobPortalUrl;
        private LocalDateTime appliedAt;
        private LocalDateTime updatedAt;
    }
}