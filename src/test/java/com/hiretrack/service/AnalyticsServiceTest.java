package com.hiretrack.service;

import com.hiretrack.dto.AnalyticsSummaryDto;
import com.hiretrack.entity.Application;
import com.hiretrack.entity.ApplicationStatus;
import com.hiretrack.entity.InterviewRound;
import com.hiretrack.repository.ApplicationRepository;
import com.hiretrack.repository.InterviewRoundRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private InterviewRoundRepository interviewRoundRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void shouldReturnZeroMetricsWhenNoApplicationsExist() {
        when(applicationRepository.findAll()).thenReturn(Collections.emptyList());
        when(interviewRoundRepository.findAll()).thenReturn(Collections.emptyList());

        AnalyticsSummaryDto summary = analyticsService.getPipelineAnalytics();

        assertThat(summary.getTotalApplications()).isZero();
        assertThat(summary.getTotalOffers()).isZero();
        assertThat(summary.getOverallOfferRatePercentage()).isZero();
        assertThat(summary.getAverageCtcOffered()).isZero();
        assertThat(summary.getInterviewClearRatePercentage()).isZero();
    }

    @Test
    void shouldCalculateOfferRateCtcStatsAndInterviewClearRate() {
        Application offered = Application.builder()
                .status(ApplicationStatus.OFFERED)
                .ctcOffered(12.0)
                .build();
        Application applied = Application.builder()
                .status(ApplicationStatus.APPLIED)
                .ctcOffered(8.0)
                .build();

        InterviewRound clearedRound = InterviewRound.builder().isCleared(true).build();
        InterviewRound pendingRound = InterviewRound.builder().isCleared(false).build();

        when(applicationRepository.findAll()).thenReturn(List.of(offered, applied));
        when(interviewRoundRepository.findAll()).thenReturn(List.of(clearedRound, pendingRound));

        AnalyticsSummaryDto summary = analyticsService.getPipelineAnalytics();

        assertThat(summary.getTotalApplications()).isEqualTo(2);
        assertThat(summary.getTotalOffers()).isEqualTo(1);
        assertThat(summary.getOverallOfferRatePercentage()).isEqualTo(50.0);
        assertThat(summary.getAverageCtcOffered()).isEqualTo(10.0);
        assertThat(summary.getMaxCtcOffered()).isEqualTo(12.0);
        assertThat(summary.getMinCtcOffered()).isEqualTo(8.0);
        assertThat(summary.getTotalInterviewsScheduled()).isEqualTo(2);
        assertThat(summary.getTotalInterviewsCleared()).isEqualTo(1);
        assertThat(summary.getInterviewClearRatePercentage()).isEqualTo(50.0);
    }
}