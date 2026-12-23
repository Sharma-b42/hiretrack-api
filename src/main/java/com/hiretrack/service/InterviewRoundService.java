package com.hiretrack.service;

import com.hiretrack.dto.InterviewRoundDto;
import com.hiretrack.dto.ScheduleConflictResponseDto;
import com.hiretrack.entity.Application;
import com.hiretrack.entity.InterviewRound;
import com.hiretrack.exception.ScheduleConflictException;
import com.hiretrack.repository.InterviewRoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewRoundService {

    private final InterviewRoundRepository interviewRoundRepository;
    private final ApplicationService applicationService;

    @CacheEvict(value = "pipelineAnalytics", allEntries = true)
    @Transactional
    public InterviewRoundDto.Response scheduleRound(InterviewRoundDto.Request request) {
        Application application = applicationService.getApplicationEntity(request.getApplicationId());

        // DSA: Run Interval Collision Check
        LocalDateTime newStart = request.getScheduledAt();
        LocalDateTime newEnd = newStart.plusMinutes(request.getDurationMinutes());

        ScheduleConflictResponseDto conflict = checkConflict(newStart, newEnd, null);
        if (conflict.isHasConflict()) {
            throw new ScheduleConflictException(String.format(
                    "Collision detected! You already have '%s' for '%s' scheduled from %s to %s.",
                    conflict.getConflictingRound(),
                    conflict.getConflictingCompany(),
                    conflict.getConflictingStartTime(),
                    conflict.getConflictingEndTime()));
        }

        InterviewRound round = InterviewRound.builder()
                .application(application)
                .roundName(request.getRoundName())
                .scheduledAt(request.getScheduledAt())
                .durationMinutes(request.getDurationMinutes())
                .interviewerFeedback(request.getInterviewerFeedback())
                .isCleared(request.getIsCleared())
                .build();

        InterviewRound saved = interviewRoundRepository.save(round);
        return mapToResponse(saved);
    }

    /**
     * DSA Interval Overlap Algorithm:
     * Checks if [newStart, newEnd] collides with any existing scheduled interview
     * rounds.
     */
    @Transactional(readOnly = true)
    public ScheduleConflictResponseDto checkConflict(LocalDateTime newStart, LocalDateTime newEnd,
            Long excludeRoundId) {
        // Query candidate rounds within a 24-hour buffer window for optimal DB index
        // usage
        LocalDateTime windowStart = newStart.minusDays(1);
        LocalDateTime windowEnd = newEnd.plusDays(1);

        List<InterviewRound> nearbyRounds = interviewRoundRepository.findRoundsInTimeRange(windowStart, windowEnd);

        for (InterviewRound existing : nearbyRounds) {
            if (excludeRoundId != null && existing.getId().equals(excludeRoundId)) {
                continue; // Skip self when updating an existing round
            }

            LocalDateTime existingStart = existing.getScheduledAt();
            LocalDateTime existingEnd = existingStart.plusMinutes(existing.getDurationMinutes());

            // Overlap condition: max(StartA, StartB) < min(EndA, EndB)
            boolean overlaps = newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart);

            if (overlaps) {
                return ScheduleConflictResponseDto.builder()
                        .hasConflict(true)
                        .message("Schedule conflict detected")
                        .conflictingRound(existing.getRoundName())
                        .conflictingCompany(existing.getApplication().getCompany().getName())
                        .conflictingStartTime(existingStart)
                        .conflictingEndTime(existingEnd)
                        .build();
            }
        }

        return ScheduleConflictResponseDto.builder()
                .hasConflict(false)
                .message("Slot is available with zero conflicts")
                .build();
    }

    @Transactional(readOnly = true)
    public List<InterviewRoundDto.Response> getRoundsByApplication(Long applicationId) {
        return interviewRoundRepository.findByApplicationId(applicationId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private InterviewRoundDto.Response mapToResponse(InterviewRound round) {
        return InterviewRoundDto.Response.builder()
                .id(round.getId())
                .applicationId(round.getApplication().getId())
                .companyName(round.getApplication().getCompany().getName())
                .roleTitle(round.getApplication().getRoleTitle())
                .roundName(round.getRoundName())
                .scheduledAt(round.getScheduledAt())
                .durationMinutes(round.getDurationMinutes())
                .interviewerFeedback(round.getInterviewerFeedback())
                .isCleared(round.getIsCleared())
                .build();
    }
}