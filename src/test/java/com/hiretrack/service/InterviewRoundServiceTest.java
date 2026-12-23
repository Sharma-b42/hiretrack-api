package com.hiretrack.service;

import com.hiretrack.dto.InterviewRoundDto;
import com.hiretrack.dto.ScheduleConflictResponseDto;
import com.hiretrack.entity.Application;
import com.hiretrack.entity.Company;
import com.hiretrack.entity.InterviewRound;
import com.hiretrack.exception.ScheduleConflictException;
import com.hiretrack.repository.InterviewRoundRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewRoundServiceTest {

    @Mock
    private InterviewRoundRepository interviewRoundRepository;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private InterviewRoundService interviewRoundService;

    private InterviewRound buildExistingRound(Long id, LocalDateTime start, int durationMins) {
        Company company = Company.builder().name("Acme Corp").build();
        Application app = Application.builder().id(10L).company(company).roleTitle("SDE Intern").build();
        return InterviewRound.builder()
                .id(id)
                .application(app)
                .roundName("Technical Round 1")
                .scheduledAt(start)
                .durationMinutes(durationMins)
                .build();
    }

    @Test
    void shouldDetectOverlappingInterviewRound() {
        LocalDateTime existingStart = LocalDateTime.of(2027, 1, 15, 10, 0);
        when(interviewRoundRepository.findRoundsInTimeRange(any(), any()))
                .thenReturn(List.of(buildExistingRound(1L, existingStart, 60)));

        ScheduleConflictResponseDto conflict = interviewRoundService.checkConflict(
                LocalDateTime.of(2027, 1, 15, 10, 30),
                LocalDateTime.of(2027, 1, 15, 11, 30),
                null);

        assertThat(conflict.isHasConflict()).isTrue();
        assertThat(conflict.getConflictingCompany()).isEqualTo("Acme Corp");
    }

    @Test
    void shouldAllowBackToBackNonOverlappingInterviewRound() {
        LocalDateTime existingStart = LocalDateTime.of(2027, 1, 15, 10, 0);
        when(interviewRoundRepository.findRoundsInTimeRange(any(), any()))
                .thenReturn(List.of(buildExistingRound(1L, existingStart, 60)));

        ScheduleConflictResponseDto conflict = interviewRoundService.checkConflict(
                LocalDateTime.of(2027, 1, 15, 11, 0),
                LocalDateTime.of(2027, 1, 15, 12, 0),
                null);

        assertThat(conflict.isHasConflict()).isFalse();
    }

    @Test
    void shouldThrowScheduleConflictExceptionWhenSchedulingOverlappingRound() {
        LocalDateTime existingStart = LocalDateTime.of(2027, 1, 15, 10, 0);
        when(applicationService.getApplicationEntity(10L))
                .thenReturn(buildExistingRound(1L, existingStart, 60).getApplication());
        when(interviewRoundRepository.findRoundsInTimeRange(any(), any()))
                .thenReturn(List.of(buildExistingRound(1L, existingStart, 60)));

        InterviewRoundDto.Request request = new InterviewRoundDto.Request();
        request.setApplicationId(10L);
        request.setRoundName("System Design");
        request.setScheduledAt(LocalDateTime.of(2027, 1, 15, 10, 15));
        request.setDurationMinutes(45);

        assertThatThrownBy(() -> interviewRoundService.scheduleRound(request))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("Collision detected!");
    }
}