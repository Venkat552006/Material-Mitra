package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.IssueReport;

public record IssueReportResponse(
        Long id,
        Long exchangeId,
        Long listingId,
        String listingName,
        String listingUnit,
        Long reporterId,
        String reporterName,
        String reporterEmail,
        String reporterRole,
        Long reportedUserId,
        String reportedUserName,
        String type,
        Integer agreedQuantity,
        Integer receivedQuantity,
        String description,
        String evidenceImageUrl,
        String status,
        String verifierNote,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static IssueReportResponse from(IssueReport r) {
        return new IssueReportResponse(
                r.getId(),
                r.getExchange().getId(),
                r.getExchange().getListing().getId(),
                r.getExchange().getListing().getName(),
                r.getExchange().getListing().getUnit(),
                r.getReporter().getId(),
                r.getReporter().getName(),
                r.getReporter().getEmail(),
                r.getReporterRole(),
                r.getReportedUser().getId(),
                r.getReportedUser().getName(),
                r.getType().name(),
                r.getAgreedQuantity(),
                r.getReceivedQuantity(),
                r.getDescription(),
                r.getEvidenceImageUrl(),
                r.getStatus(),
                r.getVerifierNote(),
                r.getCreatedAt(),
                r.getUpdatedAt());
    }
}
