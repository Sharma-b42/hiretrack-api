package com.hiretrack.service;

import com.hiretrack.dto.CompanyDto;
import com.hiretrack.entity.Company;
import com.hiretrack.exception.ResourceNotFoundException;
import com.hiretrack.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final SearchAutocompleteService searchAutocompleteService;

    @Transactional
    public CompanyDto.Response createCompany(CompanyDto.Request request) {
        if (companyRepository.existsByNameIgnoreCase(request.getName())) {
            throw new IllegalArgumentException("Company with name '" + request.getName() + "' already exists.");
        }

        Company company = Company.builder()
                .name(request.getName().trim())
                .industry(request.getIndustry())
                .tier(request.getTier())
                .build();

        Company saved = companyRepository.save(company);
        searchAutocompleteService.registerCompany(saved.getName());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CompanyDto.Response> getAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CompanyDto.Response getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
        return mapToResponse(company);
    }

    public Company getCompanyEntity(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
    }

    private CompanyDto.Response mapToResponse(Company company) {
        return CompanyDto.Response.builder()
                .id(company.getId())
                .name(company.getName())
                .industry(company.getIndustry())
                .tier(company.getTier())
                .totalApplications(company.getApplications() != null ? company.getApplications().size() : 0)
                .build();
    }
}
