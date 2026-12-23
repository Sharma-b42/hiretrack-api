package com.hiretrack.service;

import com.hiretrack.dto.ApplicationDto;
import com.hiretrack.entity.Application;
import com.hiretrack.entity.ApplicationStatus;
import com.hiretrack.entity.Company;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CompanyService companyService;

    @CacheEvict(value = "pipelineAnalytics", allEntries = true)
    @Transactional
    public ApplicationDto.Response createApplication(ApplicationDto.Request request) {
        Company company = companyService.getCompanyEntity(request.getCompanyId());

        Application application = Application.builder()
                .company(company)
                .roleTitle(request.getRoleTitle())
                .ctcOffered(request.getCtcOffered())
                .status(request.getStatus() != null ? request.getStatus() : ApplicationStatus.APPLIED)
                .jobPortalUrl(request.getJobPortalUrl())
                .build();

        Application saved = applicationRepository.save(application);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto.Response> getAllApplications() {
        return applicationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ApplicationDto.Response getApplicationById(Long id) {
        Application application = getApplicationEntity(id);
        return mapToResponse(application);
    }

    @CacheEvict(value = "pipelineAnalytics", allEntries = true)
    @Transactional
    public ApplicationDto.Response updateStatus(Long id, ApplicationStatus newStatus) {
        Application application = getApplicationEntity(id);
        application.setStatus(newStatus);
        return mapToResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto.Response> getHighPayingApplications(Double minCtc) {
        return applicationRepository.findHighPayingApplications(minCtc)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Application getApplicationEntity(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));
    }

    private ApplicationDto.Response mapToResponse(Application app) {
        return ApplicationDto.Response.builder()
                .id(app.getId())
                .companyName(app.getCompany().getName())
                .roleTitle(app.getRoleTitle())
                .ctcOffered(app.getCtcOffered())
                .status(app.getStatus())
                .jobPortalUrl(app.getJobPortalUrl())
                .appliedAt(app.getAppliedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}
