package com.hiretrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class ResumeAnalysisDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "Resume text is required")
        @Size(min = 30, max = 20000, message = "Resume text must be between 30 and 20,000 characters")
        private String resumeText;

        @NotBlank(message = "Job description text is required")
        @Size(min = 30, max = 20000, message = "Job description text must be between 30 and 20,000 characters")
        private String jobDescription;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private int matchScore;
        private List<String> strengths;
        private List<String> missingSkills;
        private List<String> interviewQuestions;
        private String summary;
    }
}
