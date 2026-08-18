package com.hiretrack.controller;

import com.hiretrack.service.SearchAutocompleteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchAutocompleteService searchAutocompleteService;

    @GetMapping("/companies")
    public ResponseEntity<List<String>> autocompleteCompanies(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(searchAutocompleteService.autocompleteCompany(query, limit));
    }

    @GetMapping("/topics")
    public ResponseEntity<List<String>> autocompleteTopics(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(searchAutocompleteService.autocompleteTopic(query, limit));
    }
}