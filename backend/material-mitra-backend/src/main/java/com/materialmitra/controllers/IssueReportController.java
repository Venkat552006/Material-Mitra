package com.materialmitra.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.IssueReportRequest;
import com.materialmitra.dto.IssueReportResponse;
import com.materialmitra.dto.IssueReportStatusRequest;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.IssueReportService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reports/issues")
public class IssueReportController {

    private final IssueReportService issueReportService;
    private final UserRepository userRepository;

    public IssueReportController(
            IssueReportService issueReportService,
            UserRepository userRepository) {

        this.issueReportService = issueReportService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<IssueReportResponse> create(
            @Valid @RequestBody IssueReportRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                issueReportService.create(currentUser(authentication), request));
    }

    @GetMapping("/mine")
    public List<IssueReportResponse> mine(Authentication authentication) {
        return issueReportService.mine(currentUser(authentication));
    }

    @GetMapping("/against-me")
    public List<IssueReportResponse> againstMe(Authentication authentication) {
        return issueReportService.againstMe(currentUser(authentication));
    }

    @GetMapping
    public List<IssueReportResponse> all(
            @RequestParam(required = false) String status,
            Authentication authentication) {

        return issueReportService.all(currentUser(authentication), status);
    }

    @PutMapping("/{id}/status")
    public IssueReportResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody IssueReportStatusRequest request,
            Authentication authentication) {

        return issueReportService.updateStatus(
                currentUser(authentication), id, request);
    }

    private User currentUser(Authentication authentication) {

        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED, "Authentication required"));
    }
}
