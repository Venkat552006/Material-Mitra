package com.materialmitra.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ReportResponse;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.HandoverProof;
import com.materialmitra.entity.ListingFlag;
import com.materialmitra.entity.Material;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.HandoverProofRepository;
import com.materialmitra.repository.ListingFlagRepository;
import com.materialmitra.repository.MaterialRepository;

/**
 * Circularity report. Only actual records are counted. Verified exchange
 * quantity is reported separately from listed and reserved quantity.
 */
@Service
public class ReportService {

    private final MaterialRepository materialRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;
    private final HandoverProofRepository proofRepository;
    private final ListingFlagRepository flagRepository;

    public ReportService(
            MaterialRepository materialRepository,
            ExchangeRequestRepository requestRepository,
            ExchangeRepository exchangeRepository,
            HandoverProofRepository proofRepository,
            ListingFlagRepository flagRepository) {

        this.materialRepository = materialRepository;
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
        this.proofRepository = proofRepository;
        this.flagRepository = flagRepository;
    }

    public ReportResponse build(String fromStr, String toStr, String category) {

        LocalDate from = parseDate(fromStr, "from");
        LocalDate to = parseDate(toStr, "to");

        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "'from' date must be on or before 'to' date");
        }

        String categoryFilter = normalize(category);

        List<Material> allListings = materialRepository.findAll();
        List<ExchangeRequest> allRequests = requestRepository.findAll();
        List<Exchange> allExchanges = exchangeRepository.findAll();
        List<HandoverProof> allProofs = proofRepository.findAll();

        Map<Long, HandoverProof> proofByExchange = new LinkedHashMap<>();
        for (HandoverProof proof : allProofs) {
            proofByExchange.put(proof.getExchange().getId(), proof);
        }

        Map<String, long[]> categoryStats = new TreeMap<>();
        Map<String, Long> listingStatus = new TreeMap<>();
        Map<String, Long> requestStatus = new TreeMap<>();
        Map<String, Long> exchangeStatus = new TreeMap<>();
        Map<String, long[]> timeline = new TreeMap<>();

        long listedQty = 0;
        long activeListings = 0;
        long listings = 0;

        for (Material m : allListings) {
            if (categoryFilter != null
                    && !categoryFilter.equalsIgnoreCase(m.getCategory())) {
                continue;
            }
            if (!inRange(m.getCreatedAt(), from, to)) {
                continue;
            }

            String status = m.getStatus();
            listingStatus.merge(status, 1L, Long::sum);

            if ("REMOVED".equals(status)) {
                continue;
            }

            listings++;
            if ("ACTIVE".equals(status) || "RESERVED".equals(status)) {
                activeListings++;
            }

            int qty = m.getQuantity() == null ? 0 : m.getQuantity();
            listedQty += qty;
            categoryStats.computeIfAbsent(normalizeCategory(m.getCategory()),
                    k -> new long[8])[1] += qty;
            categoryStats.get(normalizeCategory(m.getCategory()))[0] += 1;

            addTimeline(timeline, m.getCreatedAt(), 0, qty);
        }

        long requestedQty = 0;
        long requestCount = 0;

        for (ExchangeRequest r : allRequests) {
            if (!matchesCategory(r.getListing(), categoryFilter)) {
                continue;
            }
            if (!inRange(r.getCreatedAt(), from, to)) {
                continue;
            }

            requestStatus.merge(r.getStatus(), 1L, Long::sum);

            if ("CANCELLED".equals(r.getStatus())) {
                continue;
            }

            requestCount++;
            int qty = r.getRequestedQty() == null ? 0 : r.getRequestedQty();
            requestedQty += qty;

            long[] row = categoryStats.computeIfAbsent(
                    normalizeCategory(r.getListing().getCategory()),
                    k -> new long[8]);
            row[3] += 1;
            row[4] += qty;

            addTimeline(timeline, r.getCreatedAt(), 1, qty);
        }

        long acceptedRequests = 0;
        long acceptedQty = 0;
        long exchangeCount = 0;
        long completedExchanges = 0;
        long exchangedQty = 0;
        long verifiedExchanges = 0;
        long verifiedQty = 0;

        for (Exchange e : allExchanges) {
            if (!matchesCategory(e.getListing(), categoryFilter)) {
                continue;
            }
            if (!inRange(e.getCreatedAt(), from, to)) {
                continue;
            }

            exchangeStatus.merge(e.getStatus(), 1L, Long::sum);
            exchangeCount++;

            int agreed = e.getAgreedQty() == null ? 0 : e.getAgreedQty();
            acceptedRequests++;
            acceptedQty += agreed;

            long[] row = categoryStats.computeIfAbsent(
                    normalizeCategory(e.getListing().getCategory()),
                    k -> new long[8]);
            row[5] += agreed;

            HandoverProof proof = proofByExchange.get(e.getId());

            if ("COMPLETED".equals(e.getStatus()) && proof != null
                    && proof.getFinalQty() != null) {

                LocalDateTime completedAt = proof.getConfirmedAt() != null
                        ? proof.getConfirmedAt()
                        : e.getUpdatedAt();

                if (inRange(completedAt, from, to)) {
                    completedExchanges++;
                    int finalQty = proof.getFinalQty();
                    exchangedQty += finalQty;
                    row[6] += finalQty;
                    addTimeline(timeline, completedAt, 2, finalQty);
                }

                LocalDateTime verifiedAt = proof.getVerifiedAt();

                if (proof.getVerifiedBy() != null && verifiedAt != null
                        && inRange(verifiedAt, from, to)) {
                    verifiedExchanges++;
                    int finalQty = proof.getFinalQty();
                    verifiedQty += finalQty;
                    row[7] += finalQty;
                    addTimeline(timeline, verifiedAt, 3, finalQty);
                }
            }
        }

        long openFlags = flagRepository
                .findByStatusOrderByCreatedAtDesc("OPEN")
                .stream()
                .filter(f -> categoryFilter == null
                        || categoryFilter.equalsIgnoreCase(
                                f.getListing().getCategory()))
                .count();

        List<ReportResponse.CategoryRow> byCategory = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : categoryStats.entrySet()) {
            long[] v = entry.getValue();
            byCategory.add(new ReportResponse.CategoryRow(
                    entry.getKey(), v[0], v[1], v[3], v[4], v[5], v[6], v[7]));
        }

        List<ReportResponse.TimelineRow> timelineRows = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : timeline.entrySet()) {
            long[] v = entry.getValue();
            timelineRows.add(new ReportResponse.TimelineRow(
                    entry.getKey(), v[0], v[1], v[2], v[3]));
        }

        ReportResponse.Totals totals = new ReportResponse.Totals(
                listings,
                activeListings,
                listedQty,
                requestCount,
                requestedQty,
                acceptedRequests,
                acceptedQty,
                exchangeCount,
                completedExchanges,
                exchangedQty,
                verifiedExchanges,
                verifiedQty,
                openFlags);

        return new ReportResponse(
                LocalDateTime.now().toString(),
                from != null ? from.toString() : null,
                to != null ? to.toString() : null,
                categoryFilter != null
                        ? categoryFilter.toUpperCase(Locale.ROOT)
                        : null,
                totals,
                byCategory,
                listingStatus,
                requestStatus,
                exchangeStatus,
                timelineRows);
    }

    public String reportCsv(String fromStr, String toStr, String category) {

        ReportResponse report = build(fromStr, toStr, category);
        StringBuilder csv = new StringBuilder();

        csv.append("Category,Listings,Listed Quantity,Requests,Requested Quantity,"
                + "Accepted Quantity,Exchanged Quantity,Verified Quantity\n");

        for (ReportResponse.CategoryRow row : report.byCategory()) {
            csv.append(csvValue(row.category())).append(',')
                    .append(row.listings()).append(',')
                    .append(row.listedQty()).append(',')
                    .append(row.requests()).append(',')
                    .append(row.requestedQty()).append(',')
                    .append(row.acceptedQty()).append(',')
                    .append(row.exchangedQty()).append(',')
                    .append(row.verifiedQty()).append('\n');
        }

        ReportResponse.Totals t = report.totals();
        csv.append("TOTAL,")
                .append(t.listings()).append(',')
                .append(t.listedQty()).append(',')
                .append(t.requests()).append(',')
                .append(t.requestedQty()).append(',')
                .append(t.acceptedQty()).append(',')
                .append(t.exchangedQty()).append(',')
                .append(t.verifiedQty()).append('\n');

        return csv.toString();
    }

    public String exchangesCsv(String fromStr, String toStr, String category) {

        LocalDate from = parseDate(fromStr, "from");
        LocalDate to = parseDate(toStr, "to");
        String categoryFilter = normalize(category);

        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "'from' date must be on or before 'to' date");
        }

        Map<Long, HandoverProof> proofByExchange = new LinkedHashMap<>();
        for (HandoverProof proof : proofRepository.findAll()) {
            proofByExchange.put(proof.getExchange().getId(), proof);
        }

        StringBuilder csv = new StringBuilder();
        csv.append("Exchange ID,Listing,Category,Supplier,Buyer,Agreed Quantity,"
                + "Unit,Final Quantity,Status,Pickup Slot,Created At,Completed At,"
                + "Verified By\n");

        for (Exchange e : exchangeRepository.findAllByOrderByCreatedAtDesc()) {
            if (!matchesCategory(e.getListing(), categoryFilter)) {
                continue;
            }
            if (!inRange(e.getCreatedAt(), from, to)) {
                continue;
            }

            HandoverProof proof = proofByExchange.get(e.getId());

            csv.append(e.getId()).append(',')
                    .append(csvValue(e.getListing().getName())).append(',')
                    .append(csvValue(e.getListing().getCategory())).append(',')
                    .append(csvValue(e.getSupplier().getName())).append(',')
                    .append(csvValue(e.getBuyer().getName())).append(',')
                    .append(e.getAgreedQty()).append(',')
                    .append(csvValue(e.getListing().getUnit())).append(',')
                    .append(proof != null && proof.getFinalQty() != null
                            ? proof.getFinalQty() : "")
                    .append(',')
                    .append(csvValue(e.getStatus())).append(',')
                    .append(csvValue(e.getPickupSlot())).append(',')
                    .append(csvValue(String.valueOf(e.getCreatedAt()))).append(',')
                    .append(proof != null && proof.getConfirmedAt() != null
                            ? csvValue(String.valueOf(proof.getConfirmedAt())) : "")
                    .append(',')
                    .append(proof != null && proof.getVerifiedBy() != null
                            ? csvValue(proof.getVerifiedBy().getName()) : "")
                    .append('\n');
        }

        return csv.toString();
    }

    private void addTimeline(Map<String, long[]> timeline,
            LocalDateTime time, int index, long qty) {

        if (time == null) {
            return;
        }

        String date = time.toLocalDate().toString();
        timeline.computeIfAbsent(date, k -> new long[4])[index] += qty;
    }

    private boolean matchesCategory(Material listing, String categoryFilter) {
        return categoryFilter == null || listing == null
                || categoryFilter.equalsIgnoreCase(listing.getCategory());
    }

    private boolean inRange(LocalDateTime time, LocalDate from, LocalDate to) {

        if (from == null && to == null) {
            return true;
        }

        if (time == null) {
            return false;
        }

        LocalDate date = time.toLocalDate();

        return (from == null || !date.isBefore(from))
                && (to == null || !date.isAfter(to));
    }

    private LocalDate parseDate(String value, String field) {

        String normalized = normalize(value);

        if (normalized == null) {
            return null;
        }

        try {
            return LocalDate.parse(normalized);
        } catch (DateTimeParseException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid '" + field + "' date. Use YYYY-MM-DD.");
        }
    }

    private String normalizeCategory(String category) {
        String value = normalize(category);
        return value == null ? "OTHER" : value.toUpperCase(Locale.ROOT);
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String csvValue(String value) {

        if (value == null) {
            return "";
        }

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
