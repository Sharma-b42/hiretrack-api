package com.hiretrack.service;

import com.hiretrack.dto.AnalyticsSummaryDto;
import com.hiretrack.entity.Application;
import com.hiretrack.entity.ApplicationStatus;
import com.hiretrack.entity.InterviewRound;
import com.hiretrack.repository.ApplicationRepository;
import com.hiretrack.repository.InterviewRoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

        private final ApplicationRepository applicationRepository;
        private final InterviewRoundRepository interviewRoundRepository;

        @SuppressWarnings("null")
        @Cacheable("pipelineAnalytics")
        @Transactional(readOnly = true)
        public AnalyticsSummaryDto getPipelineAnalytics() {
                List<Application> applications = applicationRepository.findAll();
                List<InterviewRound> rounds = interviewRoundRepository.findAll();

                long totalApps = applications.size();

                if (totalApps == 0) {
                        return AnalyticsSummaryDto.builder()
                                        .totalApplications(0)
                                        .totalOffers(0)
                                        .overallOfferRatePercentage(0.0)
                                        .countByStatus(Collections.emptyMap())
                                        .percentageByStatus(Collections.emptyMap())
                                        .averageCtcOffered(0.0)
                                        .maxCtcOffered(0.0)
                                        .minCtcOffered(0.0)
                                        .totalInterviewsScheduled(0)
                                        .totalInterviewsCleared(0)
                                        .interviewClearRatePercentage(0.0)
                                        .build();
                }

                // 1. Group applications by Status (Java Streams groupingBy)
                Map<ApplicationStatus, Long> countByStatus = applications.stream()
                                .collect(Collectors.groupingBy(Application::getStatus, Collectors.counting()));

                // 2. Compute percentage distribution per status
                Map<ApplicationStatus, Double> percentageByStatus = countByStatus.entrySet().stream()
                                .collect(Collectors.toMap(
                                                Map.Entry::getKey,
                                                entry -> roundToTwoDecimals(
                                                                ((double) entry.getValue() / totalApps) * 100.0)));

                // 3. Calculate Offer conversion rate
                long totalOffers = countByStatus.getOrDefault(ApplicationStatus.OFFERED, 0L);
                double offerRate = roundToTwoDecimals(((double) totalOffers / totalApps) * 100.0);

                // 4. Compute CTC Statistics using DoubleSummaryStatistics
                DoubleSummaryStatistics ctcStats = applications.stream()
                                .map(Application::getCtcOffered)
                                .filter(Objects::nonNull)
                                .mapToDouble(Double::doubleValue)
                                .summaryStatistics();

                double avgCtc = ctcStats.getCount() > 0 ? roundToTwoDecimals(ctcStats.getAverage()) : 0.0;
                double maxCtc = ctcStats.getCount() > 0 ? ctcStats.getMax() : 0.0;
                double minCtc = ctcStats.getCount() > 0 ? ctcStats.getMin() : 0.0;

                // 5. Compute Interview Clearance metrics
                long totalRounds = rounds.size();
                long clearedRounds = rounds.stream()
                                .filter(r -> Boolean.TRUE.equals(r.getIsCleared()))
                                .count();

                double interviewClearRate = totalRounds > 0
                                ? roundToTwoDecimals(((double) clearedRounds / totalRounds) * 100.0)
                                : 0.0;

                return AnalyticsSummaryDto.builder()
                                .totalApplications(totalApps)
                                .totalOffers(totalOffers)
                                .overallOfferRatePercentage(offerRate)
                                .countByStatus(countByStatus)
                                .percentageByStatus(percentageByStatus)
                                .averageCtcOffered(avgCtc)
                                .maxCtcOffered(maxCtc)
                                .minCtcOffered(minCtc)
                                .totalInterviewsScheduled(totalRounds)
                                .totalInterviewsCleared(clearedRounds)
                                .interviewClearRatePercentage(interviewClearRate)
                                .build();
        }

        private double roundToTwoDecimals(double value) {
                return BigDecimal.valueOf(value)
                                .setScale(2, RoundingMode.HALF_UP)
                                .doubleValue();
        }
}