package com.hiretrack.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class CompanyDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "Company name cannot be blank")
        private String name;
        private String industry;
        private String tier;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String industry;
        private String tier;
        private Integer totalApplications;
    }
}