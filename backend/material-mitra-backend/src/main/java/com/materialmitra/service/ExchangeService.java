package com.materialmitra.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.HandoverRequest;
import com.materialmitra.dto.RequestActionRequest;
import com.materialmitra.dto.RequestCreateRequest;
import com.materialmitra.dto.RequestEventResponse;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.dto.ScheduleRequest;
import com.materialmitra.dto.VerifyExchangeRequest;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.HandoverProof;
import com.materialmitra.entity.Material;
import com.materialmitra.entity.RequestEvent;
import com.materialmitra.entity.User;
import com.materialmitra.repository.ExchangeRepository;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.HandoverProofRepository;
import com.materialmitra.repository.MaterialRepository;
import com.materialmitra.repository.RequestEventRepository;

@Service
public class ExchangeService {

    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;
    private final MaterialRepository materialRepository;
    private final RequestEventRepository eventRepository;
    private final HandoverProofRepository proofRepository;
    private final NotificationService notificationService;

    public ExchangeService(
            ExchangeRequestRepository requestRepository,
            ExchangeRepository exchangeRepository,
            MaterialRepository materialRepository,
            RequestEventRepository eventRepository,
            HandoverProofRepository proofRepository,
            NotificationService notificationService) {

        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
        this.materialRepository = materialRepository;
        this.eventRepository = eventRepository;
        this.proofRepository = proofRepository;
        this.notificationService = notificationService;
    }

    /* ---------------- Requests ---------------- */

    @Transactional
    public RequestResponse createRequest(User buyer, Long listingId,
            RequestCreateRequest request) {

        Material listing = materialRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (listing.getOwner().getId().equals(buyer.getId())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "You cannot request your own listing");
        }

        if (!"ACTIVE".equals(listing.getStatus())
                && !"RESERVED".equals(listing.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing is not open for requests");
        }

        int qty = request.getRequestedQty();

        if (qty > listing.getAvailableQuantity()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Requested quantity exceeds available quantity ("
                            + listing.getAvailableQuantity() + " "
                            + listing.getUnit() + ")");
        }

        ExchangeRequest req = new ExchangeRequest();
        req.setListing(listing);
        req.setBuyer(buyer);
        req.setRequestedQty(qty);
        req.setProposedTerms(trimToNull(request.getProposedTerms()));
        req.setStatus("PENDING");
        req = requestRepository.save(req);

        eventRepository.save(new RequestEvent(req, buyer, "CREATED", qty,
                req.getProposedTerms(), null));

        notificationService.notify(listing.getOwner(),
                buyer.getName() + " requested " + qty + " " + listing.getUnit()
                        + " of '" + listing.getName() + "'.",
                "REQUEST", "/orders");

        return toRequestResponse(req);
    }

    @Transactional
    public RequestResponse actOnRequest(User actor, Long requestId,
            RequestActionRequest request) {

        ExchangeRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Request not found"));

        Material listing = materialRepository
                .findByIdForUpdate(req.getListing().getId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        boolean isSupplier = listing.getOwner().getId().equals(actor.getId());
        boolean isBuyer = req.getBuyer().getId().equals(actor.getId());

        if (!isSupplier && !isBuyer) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You are not part of this request");
        }

        String action = request.getAction().trim().toUpperCase(Locale.ROOT);
        String status = req.getStatus();
        String note = trimToNull(request.getNote());

        if (isSupplier) {
            switch (action) {
                case "ACCEPT" -> {
                    requireOpenForNegotiation(status);
                    int agreed = request.getQuantity() != null
                            ? request.getQuantity()
                            : defaultAgreedQty(req);
                    Exchange exchange = lockAndCreateExchange(
                            req, listing, actor, agreed, request.getTerms(), note);
                    notificationService.notify(req.getBuyer(),
                            "Your request for '" + listing.getName()
                                    + "' was accepted for " + exchange.getAgreedQty()
                                    + " " + listing.getUnit()
                                    + ". Please schedule a pickup.",
                            "EXCHANGE", "/orders");
                    return toRequestResponse(req);
                }
                case "REJECT" -> {
                    requireOpenForNegotiation(status);
                    req.setStatus("REJECTED");
                    if (note != null) {
                        req.setSupplierNote(note);
                    }
                    requestRepository.save(req);
                    eventRepository.save(new RequestEvent(
                            req, actor, "REJECTED", req.getRequestedQty(),
                            null, note));
                    notificationService.notify(req.getBuyer(),
                            "Your request for '" + listing.getName()
                                    + "' was rejected by the supplier.",
                            "REQUEST", "/orders");
                    return toRequestResponse(req);
                }
                case "COUNTER" -> {
                    requireOpenForNegotiation(status);
                    int counterQty = requireCounterQty(request.getQuantity());
                    if (counterQty > listing.getAvailableQuantity()) {
                        throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                                "Counter quantity exceeds available quantity ("
                                        + listing.getAvailableQuantity() + ")");
                    }
                    req.setStatus("COUNTERED");
                    req.setCounterQty(counterQty);
                    req.setCounterTerms(trimToNull(request.getTerms()));
                    if (note != null) {
                        req.setSupplierNote(note);
                    }
                    requestRepository.save(req);
                    eventRepository.save(new RequestEvent(
                            req, actor, "COUNTERED", counterQty,
                            req.getCounterTerms(), note));
                    notificationService.notify(req.getBuyer(),
                            "The supplier proposed " + counterQty + " "
                                    + listing.getUnit() + " for '"
                                    + listing.getName() + "'.",
                            "REQUEST", "/orders");
                    return toRequestResponse(req);
                }
                default -> throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Supplier action must be ACCEPT, REJECT or COUNTER");
            }
        }

        switch (action) {
            case "ACCEPT_COUNTER" -> {
                if (!"COUNTERED".equals(status)) {
                    throw new ApiException(HttpStatus.CONFLICT,
                            "There is no counter offer to accept");
                }
                int agreed = req.getCounterQty() != null
                        ? req.getCounterQty()
                        : req.getRequestedQty();
                lockAndCreateExchange(req, listing, actor, agreed,
                        req.getCounterTerms(), note);
                notificationService.notify(listing.getOwner(),
                        req.getBuyer().getName() + " accepted your counter offer for '"
                                + listing.getName() + "' ("
                                + agreed + " " + listing.getUnit()
                                + "). Pickup can now be scheduled.",
                        "EXCHANGE", "/orders");
                return toRequestResponse(req);
            }
            case "CANCEL" -> {
                if (!"PENDING".equals(status) && !"COUNTERED".equals(status)) {
                    throw new ApiException(HttpStatus.CONFLICT,
                            "Only open requests can be cancelled");
                }
                req.setStatus("CANCELLED");
                requestRepository.save(req);
                eventRepository.save(new RequestEvent(
                        req, actor, "CANCELLED", req.getRequestedQty(),
                        null, note));
                notificationService.notify(listing.getOwner(),
                        req.getBuyer().getName() + " cancelled the request for '"
                                + listing.getName() + "'.",
                        "REQUEST", "/orders");
                return toRequestResponse(req);
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Buyer action must be ACCEPT_COUNTER or CANCEL");
        }
    }

    /**
     * Creates a request and an exchange for a broadcast selection and reserves
     * the quantity with the same row-lock logic used by normal acceptance.
     */
    @Transactional
    public Exchange createFromBroadcast(User buyer, Long listingId,
            int agreedQty, String terms, String note) {

        Material listing = materialRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (!"ACTIVE".equals(listing.getStatus())
                && !"RESERVED".equals(listing.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing is not open for requests");
        }

        if (listing.getOwner().getId().equals(buyer.getId())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "You cannot request your own listing");
        }

        ExchangeRequest req = new ExchangeRequest();
        req.setListing(listing);
        req.setBuyer(buyer);
        req.setRequestedQty(agreedQty);
        req.setProposedTerms(trimToNull(terms));
        req.setStatus("PENDING");
        req = requestRepository.save(req);

        eventRepository.save(new RequestEvent(req, buyer, "CREATED",
                agreedQty, req.getProposedTerms(), null));

        Exchange exchange = lockAndCreateExchange(
                req, listing, buyer, agreedQty, terms, note);

        notificationService.notify(listing.getOwner(),
                buyer.getName() + " selected you for a broadcast request and "
                        + "requested " + agreedQty + " " + listing.getUnit()
                        + " of '" + listing.getName() + "'.",
                "BROADCAST", "/orders");

        return exchange;
    }

    public List<RequestResponse> listIncoming(User user) {
        return requestRepository
                .findByListingOwnerEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(this::toRequestResponse)
                .toList();
    }

    public List<RequestResponse> listOutgoing(User user) {
        return requestRepository
                .findByBuyerEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(this::toRequestResponse)
                .toList();
    }

    /* ---------------- Exchanges ---------------- */

    public List<ExchangeResponse> listExchanges(User user) {

        Map<Long, Exchange> result = new LinkedHashMap<>();

        for (Exchange e : exchangeRepository
                .findBySupplierEmailOrderByCreatedAtDesc(user.getEmail())) {
            result.put(e.getId(), e);
        }

        for (Exchange e : exchangeRepository
                .findByBuyerEmailOrderByCreatedAtDesc(user.getEmail())) {
            result.putIfAbsent(e.getId(), e);
        }

        return result.values().stream()
                .sorted(Comparator.comparing(
                        Exchange::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toExchangeResponse)
                .toList();
    }

    public List<ExchangeResponse> listForModeration(User user) {

        if (!"VERIFIER".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This action requires the VERIFIER role");
        }

        Map<Long, Exchange> result = new LinkedHashMap<>();

        for (Exchange e : exchangeRepository.findByStatusOrderByCreatedAtDesc("DISPUTED")) {
            result.put(e.getId(), e);
        }

        for (Exchange e : exchangeRepository.findByStatusOrderByCreatedAtDesc("HANDOVER_PENDING")) {
            result.put(e.getId(), e);
        }

        return result.values().stream()
                .map(this::toExchangeResponse)
                .toList();
    }

    public ExchangeResponse getExchange(User user, Long exchangeId) {

        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Exchange not found"));

        if (!isParty(exchange, user) && !"VERIFIER".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You cannot view this exchange");
        }

        return toExchangeResponse(exchange);
    }

    @Transactional
    public ExchangeResponse schedule(User user, Long exchangeId,
            ScheduleRequest request) {

        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Exchange not found"));

        if (!isParty(exchange, user)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Only the buyer or supplier can schedule this pickup");
        }

        if (!"SCHEDULED".equals(exchange.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Pickup can only be scheduled for a newly accepted exchange");
        }

        String slot = request.getPickupSlot().trim();
        exchange.setPickupSlot(slot);
        exchangeRepository.save(exchange);

        eventRepository.save(new RequestEvent(
                exchange.getRequest(), user, "SCHEDULED",
                exchange.getAgreedQty(), slot, null));

        notifyOtherParty(exchange, user,
                "Pickup for '" + exchange.getListing().getName()
                        + "' was scheduled: " + slot + ".");

        return toExchangeResponse(exchange);
    }

    @Transactional
    public ExchangeResponse handover(User user, Long exchangeId,
            HandoverRequest request) {

        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Exchange not found"));

        boolean isSupplier = exchange.getSupplier().getId().equals(user.getId());
        boolean isBuyer = exchange.getBuyer().getId().equals(user.getId());

        if (!isSupplier && !isBuyer) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Only the buyer or supplier can confirm this handover");
        }

        String status = exchange.getStatus();

        if (!"SCHEDULED".equals(status) && !"HANDOVER_PENDING".equals(status)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Handover cannot be confirmed in status " + status);
        }

        if (exchange.getPickupSlot() == null
                || exchange.getPickupSlot().isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Schedule a pickup slot before confirming handover");
        }

        int qty = request.getQuantity();

        if (qty > exchange.getAgreedQty()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Confirmed quantity cannot exceed the agreed quantity ("
                            + exchange.getAgreedQty() + ")");
        }

        if (isSupplier) {
            exchange.setSupplierQty(qty);
            exchange.setSupplierConfirmed(true);
        } else {
            exchange.setBuyerQty(qty);
            exchange.setBuyerConfirmed(true);
        }

        Material listing = exchange.getListing();

        if (exchange.getSupplierConfirmed() && exchange.getBuyerConfirmed()) {

            HandoverProof proof = proofRepository
                    .findByExchangeId(exchange.getId())
                    .orElseGet(() -> {
                        HandoverProof p = new HandoverProof();
                        p.setExchange(exchange);
                        return p;
                    });

            proof.setSupplierQty(exchange.getSupplierQty());
            proof.setBuyerQty(exchange.getBuyerQty());

            if (request.getProofUrl() != null
                    && !request.getProofUrl().isBlank()) {
                proof.setProofUrl(request.getProofUrl().trim());
            }
            if (request.getNote() != null && !request.getNote().isBlank()) {
                proof.setNote(request.getNote().trim());
            }

            boolean equal = exchange.getSupplierQty()
                    .equals(exchange.getBuyerQty());

            if (equal) {
                exchange.setStatus("COMPLETED");
                proof.setFinalQty(exchange.getSupplierQty());
                proof.setConfirmedAt(LocalDateTime.now());
                proofRepository.save(proof);
                exchangeRepository.save(exchange);

                eventRepository.save(new RequestEvent(
                        exchange.getRequest(), user, "HANDOVER",
                        exchange.getSupplierQty(), null,
                        "Both parties confirmed the handover"));
                notificationService.notify(exchange.getBuyer(),
                        "Exchange for '" + listing.getName()
                                + "' is complete. Quantity: "
                                + exchange.getSupplierQty() + " "
                                + listing.getUnit() + ".",
                        "EXCHANGE", "/orders");
                notificationService.notify(exchange.getSupplier(),
                        "Exchange for '" + listing.getName()
                                + "' is complete. Quantity: "
                                + exchange.getSupplierQty() + " "
                                + listing.getUnit() + ".",
                        "EXCHANGE", "/orders");
            } else {
                exchange.setStatus("DISPUTED");
                proof.setConfirmedAt(LocalDateTime.now());
                proofRepository.save(proof);
                exchangeRepository.save(exchange);

                eventRepository.save(new RequestEvent(
                        exchange.getRequest(), user, "HANDOVER",
                        null, null,
                        "Quantity mismatch: supplier confirmed "
                                + exchange.getSupplierQty()
                                + ", buyer confirmed "
                                + exchange.getBuyerQty()));

                String message = "Quantity mismatch on '" + listing.getName()
                        + "': supplier confirmed " + exchange.getSupplierQty()
                        + ", buyer confirmed " + exchange.getBuyerQty()
                        + ". A verifier will review this exchange.";

                notificationService.notify(exchange.getBuyer(), message,
                        "DISPUTE", "/orders");
                notificationService.notify(exchange.getSupplier(), message,
                        "DISPUTE", "/orders");
                notificationService.notifyVerifiers(
                        "Disputed handover on '" + listing.getName()
                                + "' (#" + exchange.getId() + ") needs review.",
                        "DISPUTE", "/moderation");
            }
        } else {
            exchange.setStatus("HANDOVER_PENDING");
            exchangeRepository.save(exchange);

            eventRepository.save(new RequestEvent(
                    exchange.getRequest(), user, "HANDOVER", qty, null,
                    request.getNote()));

            notifyOtherParty(exchange, user,
                    user.getName() + " confirmed handover of " + qty + " "
                            + listing.getUnit() + " for '"
                            + listing.getName() + "'. Please confirm your side.");
        }

        return toExchangeResponse(exchange);
    }

    @Transactional
    public ExchangeResponse verifyExchange(User verifier, Long exchangeId,
            VerifyExchangeRequest request) {

        if (!"VERIFIER".equals(verifier.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This action requires the VERIFIER role");
        }

        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Exchange not found"));

        if (!"DISPUTED".equals(exchange.getStatus())
                && !"HANDOVER_PENDING".equals(exchange.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only disputed or pending handovers can be verified");
        }

        if (request.getQuantity() > exchange.getAgreedQty()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Verified quantity cannot exceed the agreed quantity ("
                            + exchange.getAgreedQty() + ")");
        }

        HandoverProof proof = proofRepository
                .findByExchangeId(exchange.getId())
                .orElseGet(() -> {
                    HandoverProof p = new HandoverProof();
                    p.setExchange(exchange);
                    return p;
                });

        proof.setSupplierQty(exchange.getSupplierQty());
        proof.setBuyerQty(exchange.getBuyerQty());
        proof.setFinalQty(request.getQuantity());
        if (request.getNote() != null && !request.getNote().isBlank()) {
            proof.setNote(request.getNote().trim());
        }
        proof.setVerifiedBy(verifier);
        proof.setVerifiedAt(LocalDateTime.now());
        if (proof.getConfirmedAt() == null) {
            proof.setConfirmedAt(LocalDateTime.now());
        }
        proofRepository.save(proof);

        exchange.setStatus("COMPLETED");
        exchangeRepository.save(exchange);

        eventRepository.save(new RequestEvent(
                exchange.getRequest(), verifier, "VERIFIED",
                request.getQuantity(), null, request.getNote()));

        Material listing = exchange.getListing();

        notificationService.notify(exchange.getBuyer(),
                "Verifier confirmed the exchange for '" + listing.getName()
                        + "': " + request.getQuantity() + " "
                        + listing.getUnit() + ".",
                "VERIFIED", "/orders");
        notificationService.notify(exchange.getSupplier(),
                "Verifier confirmed the exchange for '" + listing.getName()
                        + "': " + request.getQuantity() + " "
                        + listing.getUnit() + ".",
                "VERIFIED", "/orders");

        return toExchangeResponse(exchange);
    }

    /* ---------------- Helpers ---------------- */

    private Exchange lockAndCreateExchange(ExchangeRequest req,
            Material listing, User actor, int agreedQty, String terms,
            String note) {

        if (agreedQty <= 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Agreed quantity must be positive");
        }

        int available = listing.getAvailableQuantity();

        if (agreedQty > available) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only " + available + " " + listing.getUnit()
                            + " available. Quantity cannot be locked.");
        }

        listing.setAvailableQuantity(available - agreedQty);
        listing.setReservedQuantity(listing.getReservedQuantity() + agreedQty);

        if (listing.getAvailableQuantity() <= 0) {
            listing.setStatus("RESERVED");
        }

        materialRepository.save(listing);

        req.setStatus("ACCEPTED");
        if (note != null) {
            req.setSupplierNote(note);
        }
        requestRepository.save(req);

        Exchange exchange = new Exchange();
        exchange.setRequest(req);
        exchange.setListing(listing);
        exchange.setBuyer(req.getBuyer());
        exchange.setSupplier(listing.getOwner());
        exchange.setAgreedQty(agreedQty);
        exchange.setStatus("SCHEDULED");
        exchange = exchangeRepository.save(exchange);

        eventRepository.save(new RequestEvent(
                req, actor, "ACCEPTED", agreedQty, trimToNull(terms), note));

        return exchange;
    }

    private void requireOpenForNegotiation(String status) {
        if (!"PENDING".equals(status) && !"COUNTERED".equals(status)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This request is already " + status);
        }
    }

    private int defaultAgreedQty(ExchangeRequest req) {
        if ("COUNTERED".equals(req.getStatus()) && req.getCounterQty() != null) {
            return req.getCounterQty();
        }
        return req.getRequestedQty();
    }

    private int requireCounterQty(Integer qty) {
        if (qty == null || qty <= 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Counter quantity is required and must be positive");
        }
        return qty;
    }

    private boolean isParty(Exchange exchange, User user) {
        return exchange.getBuyer().getId().equals(user.getId())
                || exchange.getSupplier().getId().equals(user.getId());
    }

    private void notifyOtherParty(Exchange exchange, User actor, String message) {
        User buyer = exchange.getBuyer();
        User supplier = exchange.getSupplier();
        User other = actor.getId().equals(buyer.getId()) ? supplier : buyer;
        notificationService.notify(other, message, "EXCHANGE", "/orders");
    }

    private RequestResponse toRequestResponse(ExchangeRequest req) {

        Exchange exchange = exchangeRepository.findByRequestId(req.getId())
                .orElse(null);

        List<RequestEventResponse> history = eventRepository
                .findByRequestIdOrderByCreatedAtAsc(req.getId())
                .stream()
                .map(RequestEventResponse::from)
                .toList();

        Material listing = req.getListing();

        return new RequestResponse(
                req.getId(),
                listing.getId(),
                listing.getName(),
                listing.getCategory(),
                listing.getUnit(),
                listing.getImageUrl(),
                listing.getOwner().getId(),
                listing.getOwner().getName(),
                req.getBuyer().getId(),
                req.getBuyer().getName(),
                req.getBuyer().getEmail(),
                req.getRequestedQty(),
                req.getProposedTerms(),
                req.getStatus(),
                req.getCounterQty(),
                req.getCounterTerms(),
                req.getSupplierNote(),
                exchange != null ? exchange.getAgreedQty() : null,
                exchange != null ? exchange.getId() : null,
                req.getCreatedAt(),
                req.getUpdatedAt(),
                history);
    }

    private ExchangeResponse toExchangeResponse(Exchange exchange) {

        HandoverProof proof = proofRepository
                .findByExchangeId(exchange.getId())
                .orElse(null);

        Material listing = exchange.getListing();

        return new ExchangeResponse(
                exchange.getId(),
                exchange.getRequest().getId(),
                listing.getId(),
                listing.getName(),
                listing.getUnit(),
                listing.getCategory(),
                listing.getImageUrl(),
                exchange.getSupplier().getId(),
                exchange.getSupplier().getName(),
                exchange.getBuyer().getId(),
                exchange.getBuyer().getName(),
                exchange.getAgreedQty(),
                exchange.getPickupSlot(),
                exchange.getStatus(),
                exchange.getSupplierConfirmed(),
                exchange.getBuyerConfirmed(),
                exchange.getSupplierQty(),
                exchange.getBuyerQty(),
                proof != null ? proof.getFinalQty() : null,
                proof != null ? proof.getProofUrl() : null,
                proof != null ? proof.getNote() : null,
                proof != null ? proof.getConfirmedAt() : null,
                proof != null && proof.getVerifiedBy() != null
                        ? proof.getVerifiedBy().getName()
                        : null,
                proof != null ? proof.getVerifiedAt() : null,
                exchange.getCreatedAt(),
                exchange.getUpdatedAt());
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
