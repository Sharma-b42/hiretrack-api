package com.hiretrack.controller;

import com.hiretrack.dto.ApplicationDto;
import com.hiretrack.entity.ApplicationStatus;
import com.hiretrack.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationDto.Response> createApplication(@Valid @RequestBody ApplicationDto.Request request) {
        ApplicationDto.Response response = applicationService.createApplication(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ApplicationDto.Response>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDto.Response> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationDto.Response> updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.updateStatus(id, status));
    }

    @GetMapping("/high-paying")
    public ResponseEntity<List<ApplicationDto.Response>> getHighPayingApplications(
            @RequestParam(defaultValue = "15.0") Double minCtc) {
        return ResponseEntity.ok(applicationService.getHighPayingApplications(minCtc));
    }
}