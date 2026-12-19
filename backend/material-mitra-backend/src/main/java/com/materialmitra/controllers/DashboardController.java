package com.materialmitra.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.MaterialResponse;
import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.Material;
import com.materialmitra.entity.User;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.ListingFlagRepository;
import com.materialmitra.repository.MaterialRepository;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.BroadcastService;
import com.materialmitra.service.ExchangeService;
import com.materialmitra.service.IssueReportService;
import com.materialmitra.service.MaterialService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final MaterialRepository materialRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ListingFlagRepository flagRepository;
    private final UserRepository userRepository;
    private final MaterialService materialService;
    private final ExchangeService exchangeService;
    private final IssueReportService issueReportService;
    private final BroadcastService broadcastService;

    public DashboardController(
            MaterialRepository materialRepository,
            ExchangeRequestRepository requestRepository,
            ListingFlagRepository flagRepository,
            UserRepository userRepository,
            MaterialService materialService,
            ExchangeService exchangeService,
            IssueReportService issueReportService,
            BroadcastService broadcastService) {

        this.materialRepository = materialRepository;
        this.requestRepository = requestRepository;
        this.flagRepository = flagRepository;
        this.userRepository = userRepository;
        this.materialService = materialService;
        this.exchangeService = exchangeService;
        this.issueReportService = issueReportService;
        this.broadcastService = broadcastService;
    }

    @GetMapping
    public Map<String, Object> dashboard(Authentication authentication) {

        User user = currentUser(authentication);

        List<Material> myListings =
                materialRepository.findByOwnerEmail(user.getEmail());
        List<ExchangeRequest> incoming =
                requestRepository.findByListingOwnerEmailOrderByCreatedAtDesc(user.getEmail());
        List<ExchangeRequest> outgoing =
                requestRepository.findByBuyerEmailOrderByCreatedAtDesc(user.getEmail());
        List<ExchangeResponse> exchanges =
                exchangeService.listExchanges(user);

        long activeListings = myListings.stream()
                .filter(m -> "ACTIVE".equals(m.getStatus())
                        || "RESERVED".equals(m.getStatus()))
                .count();

        long availableQuantity = myListings.stream()
                .filter(m -> "ACTIVE".equals(m.getStatus())
                        || "RESERVED".equals(m.getStatus()))
                .mapToLong(Material::getAvailableQuantity)
                .sum();

        long openIncoming = incoming.stream()
                .filter(r -> "PENDING".equals(r.getStatus())
                        || "COUNTERED".equals(r.getStatus()))
                .count();

        long openOutgoing = outgoing.stream()
                .filter(r -> "PENDING".equals(r.getStatus())
                        || "COUNTERED".equals(r.getStatus()))
                .count();

        long activeExchanges = exchanges.stream()
                .filter(e -> "SCHEDULED".equals(e.status())
                        || "HANDOVER_PENDING".equals(e.status())
                        || "DISPUTED".equals(e.status()))
                .count();

        long completedExchanges = exchanges.stream()
                .filter(e -> "COMPLETED".equals(e.status()))
                .count();

        long verifiedQty = exchanges.stream()
                .filter(e -> "COMPLETED".equals(e.status())
                        && e.verifiedByName() != null
                        && e.finalQty() != null)
                .mapToLong(ExchangeResponse::finalQty)
                .sum();

        boolean verifier = "VERIFIER".equals(user.getRole());

        long openFlags = verifier
                ? flagRepository.findByStatusOrderByCreatedAtDesc("OPEN").size()
                : 0;

        long disputedExchanges = verifier
                ? exchangeService.listForModeration(user).stream()
                        .filter(e -> "DISPUTED".equals(e.status()))
                        .count()
                : 0;

        long openIssueReports = verifier
                ? issueReportService.openCountForVerifier()
                : issueReportService.openCountInvolving(user);

        Map<String, Object> totals = new LinkedHashMap<>();
        totals.put("myListings", myListings.stream()
                .filter(m -> !"REMOVED".equals(m.getStatus())).count());
        totals.put("activeListings", activeListings);
        totals.put("availableQuantity", availableQuantity);
        totals.put("incomingRequests", openIncoming);
        totals.put("outgoingRequests", openOutgoing);
        totals.put("activeExchanges", activeExchanges);
        totals.put("completedExchanges", completedExchanges);
        totals.put("verifiedQuantity", verifiedQty);
        totals.put("openFlags", openFlags);
        totals.put("disputedExchanges", disputedExchanges);
        totals.put("openIssueReports", openIssueReports);
        totals.put("openBroadcasts", broadcastService.openCount(user));

        List<MaterialResponse> recentListings =
                materialService.search(null, null, null, null, null, null,
                        null, "newest", 0, 4).content();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("role", user.getRole());
        body.put("name", user.getName());
        body.put("totals", totals);
        body.put("recentListings", recentListings);

        return body;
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
