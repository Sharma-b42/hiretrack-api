package com.hiretrack.dto;

import com.hiretrack.entity.ApplicationStatus;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSummaryDto {
    private long totalApplications;
    private long totalOffers;
    private double overallOfferRatePercentage;

    // Status distribution
    private Map<ApplicationStatus, Long> countByStatus;
    private Map<ApplicationStatus, Double> percentageByStatus;

    // CTC Metrics (in LPA)
    private Double averageCtcOffered;
    private Double maxCtcOffered;
    private Double minCtcOffered;

    // Interview Performance
    private long totalInterviewsScheduled;
    private long totalInterviewsCleared;
    private double interviewClearRatePercentage;
}