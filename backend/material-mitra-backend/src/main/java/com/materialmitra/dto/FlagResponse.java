package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.ListingFlag;

public record FlagResponse(
        Long id,
        Long listingId,
        String listingName,
        String listingStatus,
        String supplierName,
        String reporterName,
        String reason,
        String details,
        String status,
        String resolutionNote,
        String resolvedByName,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt) {

    public static FlagResponse from(ListingFlag f) {
        return new FlagResponse(
                f.getId(),
                f.getListing().getId(),
                f.getListing().getName(),
                f.getListing().getStatus(),
                f.getListing().getOwner().getName(),
                f.getReporter().getName(),
                f.getReason(),
                f.getDetails(),
                f.getStatus(),
                f.getResolutionNote(),
                f.getResolvedBy() != null ? f.getResolvedBy().getName() : null,
                f.getCreatedAt(),
                f.getResolvedAt());
    }
}
