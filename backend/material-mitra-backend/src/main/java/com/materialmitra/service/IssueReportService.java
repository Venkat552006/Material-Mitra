package com.materialmitra.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.ApiException;
import com.materialmitra.dto.IssueReportRequest;
import com.materialmitra.dto.IssueReportResponse;
import com.materialmitra.dto.IssueReportStatusRequest;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.IssueReport;
import com.materialmitra.entity.IssueType;
import com.materialmitra.entity.User;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.IssueReportRepository;

@Service
public class IssueReportService {

    private static final List<String> ACTIVE_STATUSES =
            List.of("OPEN", "UNDER_REVIEW");

    private static final Set<String> ALL_STATUSES =
            Set.of("OPEN", "UNDER_REVIEW", "RESOLVED", "REJECTED");

    private static final Set<String> VERIFIER_STATUSES =
            Set.of("UNDER_REVIEW", "RESOLVED", "REJECTED");

    private static final Set<IssueType> DISPUTE_TYPES =
            Set.of(IssueType.SHORT_QUANTITY, IssueType.NOT_DELIVERED);

    private final IssueReportRepository reportRepository;
    private final ExchangeRepository exchangeRepository;
    private final NotificationService notificationService;

    public IssueReportService(
            IssueReportRepository reportRepository,
            ExchangeRepository exchangeRepository,
            NotificationService notificationService) {

        this.reportRepository = reportRepository;
        this.exchangeRepository = exchangeRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public IssueReportResponse create(User reporter, IssueReportRequest request) {

        Exchange exchange = exchangeRepository.findById(request.getExchangeId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Exchange not found"));

        boolean isBuyer = exchange.getBuyer().getId().equals(reporter.getId());
        boolean isSupplier = exchange.getSupplier().getId().equals(reporter.getId());

        if (!isBuyer && !isSupplier) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You can only report an issue for your own exchange");
        }

        IssueType type = parseType(request.getType());

        if (reportRepository.existsByExchangeIdAndReporterIdAndStatusIn(
                exchange.getId(), reporter.getId(), ACTIVE_STATUSES)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "You already have an open report for this exchange");
        }

        if (request.getReceivedQuantity() != null
                && request.getReceivedQuantity() < 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Received quantity cannot be negative");
        }

        String role = isBuyer ? "BUYER" : "SUPPLIER";
        User other = isBuyer ? exchange.getSupplier() : exchange.getBuyer();

        IssueReport report = new IssueReport();
        report.setExchange(exchange);
        report.setReporter(reporter);
        report.setReportedUser(other);
        report.setReporterRole(role);
        report.setType(type);
        report.setAgreedQuantity(exchange.getAgreedQty());
        report.setReceivedQuantity(request.getReceivedQuantity());
        report.setDescription(request.getDescription().trim());
        report.setEvidenceImageUrl(trimToNull(request.getEvidenceImageUrl()));
        report.setStatus("OPEN");
        report = reportRepository.save(report);

        if (DISPUTE_TYPES.contains(type) && !"DISPUTED".equals(exchange.getStatus())) {
            exchange.setStatus("DISPUTED");
            exchangeRepository.save(exchange);
        }

        String listingName = exchange.getListing().getName();

        notificationService.notify(other,
                reporter.getName() + " reported an issue on exchange #"
                        + exchange.getId() + " ('" + listingName
                        + "'): " + typeLabel(type) + ".",
                "ISSUE", "/issue-reports");

        notificationService.notifyVerifiers(
                "New issue report on exchange #" + exchange.getId()
                        + " ('" + listingName + "'): " + typeLabel(type)
                        + " needs review.",
                "ISSUE", "/moderation");

        return IssueReportResponse.from(report);
    }

    public List<IssueReportResponse> mine(User user) {
        return reportRepository
                .findByReporterEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(IssueReportResponse::from)
                .toList();
    }

    public List<IssueReportResponse> againstMe(User user) {
        return reportRepository
                .findByReportedUserEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(IssueReportResponse::from)
                .toList();
    }

    public List<IssueReportResponse> all(User user, String status) {

        requireVerifier(user);

        if (status == null || status.isBlank()) {
            return reportRepository.findAllByOrderByCreatedAtDesc()
                    .stream()
                    .map(IssueReportResponse::from)
                    .toList();
        }

        String normalized = status.trim().toUpperCase(Locale.ROOT);

        if (!ALL_STATUSES.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid status filter");
        }

        return reportRepository.findByStatusOrderByCreatedAtDesc(normalized)
                .stream()
                .map(IssueReportResponse::from)
                .toList();
    }

    @Transactional
    public IssueReportResponse updateStatus(User verifier, Long id,
            IssueReportStatusRequest request) {

        requireVerifier(verifier);

        String status = request.getStatus() == null
                ? ""
                : request.getStatus().trim().toUpperCase(Locale.ROOT);

        if (!VERIFIER_STATUSES.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Status must be UNDER_REVIEW, RESOLVED or REJECTED");
        }

        IssueReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Issue report not found"));

        report.setStatus(status);

        if (request.getNote() != null) {
            report.setVerifierNote(trimToNull(request.getNote()));
        }

        report = reportRepository.save(report);

        String listingName = report.getExchange().getListing().getName();
        String message = "Issue report on exchange #"
                + report.getExchange().getId() + " ('" + listingName
                + "') is now " + status.replace('_', ' ') + ".";

        notificationService.notify(report.getReporter(), message,
                "ISSUE", "/issue-reports");
        notificationService.notify(report.getReportedUser(), message,
                "ISSUE", "/issue-reports");
        notificationService.notifyVerifiers(message, "ISSUE", "/moderation");

        return IssueReportResponse.from(report);
    }

    public long openCountForVerifier() {
        return reportRepository.countByStatusIn(ACTIVE_STATUSES);
    }

    public long openCountInvolving(User user) {
        return reportRepository.countByReporterEmailAndStatusIn(
                        user.getEmail(), ACTIVE_STATUSES)
                + reportRepository.countByReportedUserEmailAndStatusIn(
                        user.getEmail(), ACTIVE_STATUSES);
    }

    private void requireVerifier(User user) {
        if (user == null || !"VERIFIER".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This action requires the VERIFIER role");
        }
    }

    private IssueType parseType(String value) {
        try {
            return IssueType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid issue type");
        }
    }

    private String typeLabel(IssueType type) {
        return type.name().replace('_', ' ').toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
