package com.hiretrack.controller;

import com.hiretrack.dto.InterviewRoundDto;
import com.hiretrack.dto.ScheduleConflictResponseDto;
import com.hiretrack.service.InterviewRoundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
public class InterviewRoundController {

    private final InterviewRoundService interviewRoundService;

    @PostMapping
    public ResponseEntity<InterviewRoundDto.Response> scheduleRound(@Valid @RequestBody InterviewRoundDto.Request request) {
        InterviewRoundDto.Response response = interviewRoundService.scheduleRound(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/check-conflict")
    public ResponseEntity<ScheduleConflictResponseDto> checkConflict(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam Integer durationMinutes) {

        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
        return ResponseEntity.ok(interviewRoundService.checkConflict(startTime, endTime, null));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<InterviewRoundDto.Response>> getRoundsByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(interviewRoundService.getRoundsByApplication(applicationId));
    }
}
