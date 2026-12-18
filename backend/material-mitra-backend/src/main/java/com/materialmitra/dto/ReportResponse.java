package com.materialmitra.dto;

import java.util.List;
import java.util.Map;

public record ReportResponse(
        String generatedAt,
        String from,
        String to,
        String category,
        Totals totals,
        List<CategoryRow> byCategory,
        Map<String, Long> listingStatusCounts,
        Map<String, Long> requestStatusCounts,
        Map<String, Long> exchangeStatusCounts,
        List<TimelineRow> timeline) {

    public record Totals(
            long listings,
            long activeListings,
            long listedQty,
            long requests,
            long requestedQty,
            long acceptedRequests,
            long acceptedQty,
            long exchanges,
            long completedExchanges,
            long exchangedQty,
            long verifiedExchanges,
            long verifiedQty,
            long openFlags) {
    }

    public record CategoryRow(
            String category,
            long listings,
            long listedQty,
            long requests,
            long requestedQty,
            long acceptedQty,
            long exchangedQty,
            long verifiedQty) {
    }

    public record TimelineRow(
            String date,
            long listedQty,
            long requestedQty,
            long exchangedQty,
            long verifiedQty) {
    }
}
