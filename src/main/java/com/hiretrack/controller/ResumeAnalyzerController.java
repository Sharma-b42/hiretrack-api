package com.hiretrack.controller;

import com.hiretrack.dto.ResumeAnalysisDto;
import com.hiretrack.service.ResumeAnalyzerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class ResumeAnalyzerController {

    private final ResumeAnalyzerService resumeAnalyzerService;

    @PostMapping("/analyze-resume")
    public ResponseEntity<ResumeAnalysisDto.Response> analyzeResume(
            @Valid @RequestBody ResumeAnalysisDto.Request request) {
        return ResponseEntity.ok(resumeAnalyzerService.analyze(request));
    }
}