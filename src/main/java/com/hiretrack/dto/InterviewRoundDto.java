package com.hiretrack.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

public class InterviewRoundDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotNull(message = "Application ID is required")
        private Long applicationId;

        @NotBlank(message = "Round name is required (e.g. OA, Technical 1)")
        private String roundName;

        @NotNull(message = "Scheduled time is required")
        private LocalDateTime scheduledAt;

        @NotNull(message = "Duration is required")
        @Min(value = 15, message = "Duration must be at least 15 minutes")
        private Integer durationMinutes;

        private String interviewerFeedback;
        private Boolean isCleared;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private Long applicationId;
        private String companyName;
        private String roleTitle;
        private String roundName;
        private LocalDateTime scheduledAt;
        private Integer durationMinutes;
        private String interviewerFeedback;
        private Boolean isCleared;
    }
}