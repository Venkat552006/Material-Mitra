package com.materialmitra.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.ApiException;
import com.materialmitra.dto.BroadcastCreateRequest;
import com.materialmitra.dto.BroadcastRecipientResponse;
import com.materialmitra.dto.BroadcastRespondRequest;
import com.materialmitra.dto.BroadcastResponse;
import com.materialmitra.dto.IncomingBroadcastResponse;
import com.materialmitra.dto.SupplierPreviewResponse;
import com.materialmitra.entity.BroadcastRecipient;
import com.materialmitra.entity.BroadcastRequest;
import com.materialmitra.entity.BusinessProfile;
import com.materialmitra.entity.Exchange;
import com.materialmitra.entity.Material;
import com.materialmitra.entity.User;
import com.materialmitra.repository.BroadcastRecipientRepository;
import com.materialmitra.repository.BroadcastRequestRepository;
import com.materialmitra.repository.BusinessProfileRepository;
import com.materialmitra.repository.MaterialRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class BroadcastService {

    private final BroadcastRequestRepository broadcastRepository;
    private final BroadcastRecipientRepository recipientRepository;
    private final UserRepository userRepository;
    private final BusinessProfileRepository profileRepository;
    private final MaterialRepository materialRepository;
    private final ExchangeService exchangeService;
    private final NotificationService notificationService;

    public BroadcastService(
            BroadcastRequestRepository broadcastRepository,
            BroadcastRecipientRepository recipientRepository,
            UserRepository userRepository,
            BusinessProfileRepository profileRepository,
            MaterialRepository materialRepository,
            ExchangeService exchangeService,
            NotificationService notificationService) {

        this.broadcastRepository = broadcastRepository;
        this.recipientRepository = recipientRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.materialRepository = materialRepository;
        this.exchangeService = exchangeService;
        this.notificationService = notificationService;
    }

    /* ---------------- Supplier preview and matching ---------------- */

    public List<SupplierPreviewResponse> previewSuppliers(
            User buyer, String category, String location, String areaFilter) {

        requireRole(buyer, "BUYER", "Only buyers can preview broadcast suppliers");

        return matchingSuppliers(category, location, areaFilter);
    }

    private List<SupplierPreviewResponse> matchingSuppliers(
            String category, String location, String areaFilter) {

        String categoryFilter = trimToNull(category);
        String locationFilter = trimToNull(location);
        String area = trimToNull(areaFilter);

        List<SupplierPreviewResponse> result = new ArrayList<>();

        for (User supplier : userRepository.findByRoleIgnoreCase("SUPPLIER")) {

            List<Material> listings = activeListings(supplier);

            if (categoryFilter != null) {
                listings = listings.stream()
                        .filter(m -> categoryFilter.equalsIgnoreCase(m.getCategory()))
                        .toList();
            }

            if (listings.isEmpty()) {
                continue;
            }

            BusinessProfile profile = profileRepository
                    .findByUserEmail(supplier.getEmail())
                    .orElse(null);
            String serviceArea = profile != null ? profile.getServiceArea() : null;

            if (locationFilter != null
                    && !locationMatches(serviceArea, listings, locationFilter)) {
                continue;
            }

            if (area != null
                    && !locationMatches(serviceArea, listings, area)) {
                continue;
            }

            String displayLocation = serviceArea != null && !serviceArea.isBlank()
                    ? serviceArea
                    : listings.get(0).getLocation();

            result.add(new SupplierPreviewResponse(
                    supplier.getId(),
                    supplier.getName(),
                    profile != null ? profile.getOrganizationName() : null,
                    displayLocation,
                    listings.size(),
                    false));
        }

        result.sort(Comparator.comparingLong(SupplierPreviewResponse::activeListingCount)
                .reversed()
                .thenComparing(r -> r.supplierName() == null ? "" : r.supplierName()));

        return result;
    }

    private boolean locationMatches(
            String serviceArea, List<Material> listings, String term) {

        if (textMatches(serviceArea, term)) {
            return true;
        }

        for (Material listing : listings) {
            if (textMatches(listing.getLocation(), term)) {
                return true;
            }
        }

        return false;
    }

    private boolean textMatches(String haystack, String term) {

        if (haystack == null || haystack.isBlank() || term == null || term.isBlank()) {
            return false;
        }

        String value = haystack.toLowerCase(Locale.ROOT).trim();
        String wanted = term.toLowerCase(Locale.ROOT).trim();

        if (value.contains(wanted) || wanted.contains(value)) {
            return true;
        }

        for (String part : wanted.split("[,\\/]")) {
            String token = part.trim();
            if (!token.isEmpty() && (value.contains(token) || token.contains(value))) {
                return true;
            }
        }

        return false;
    }

    private List<Material> activeListings(User supplier) {
        return materialRepository.findByOwnerEmail(supplier.getEmail()).stream()
                .filter(m -> ("ACTIVE".equals(m.getStatus())
                        || "RESERVED".equals(m.getStatus()))
                        && m.getAvailableQuantity() > 0)
                .toList();
    }

    /* ---------------- Create, list, respond, select ---------------- */

    @Transactional
    public BroadcastResponse create(User buyer, BroadcastCreateRequest request) {

        requireRole(buyer, "BUYER", "Only buyers can create broadcast requests");

        String materialName = trimToNull(request.getMaterialName());
        if (materialName == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Material name is required");
        }

        String category = trimToNull(request.getCategory());
        if (category == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Category is required");
        }
        category = category.toUpperCase(Locale.ROOT);
        if (!MaterialService.CATEGORIES.contains(category)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Category must be one of " + MaterialService.CATEGORIES);
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Required quantity must be positive");
        }

        String unit = trimToNull(request.getUnit());
        if (unit == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unit is required");
        }

        String location = trimToNull(request.getLocation());
        if (location == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Location is required");
        }

        String areaFilter = trimToNull(request.getAreaFilter());

        String condition = trimToNull(request.getConditionGrade());
        if (condition != null) {
            condition = condition.toUpperCase(Locale.ROOT);
            if (!MaterialService.CONDITIONS.contains(condition)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Condition must be one of " + MaterialService.CONDITIONS);
            }
        }

        LocalDate neededBy = parseDate(request.getNeededBy());

        List<User> suppliers = new ArrayList<>();

        if (request.getSupplierIds() != null && !request.getSupplierIds().isEmpty()) {
            Set<Long> ids = new LinkedHashSet<>(request.getSupplierIds());

            for (Long id : ids) {
                if (id == null) {
                    continue;
                }
                userRepository.findById(id)
                        .filter(u -> "SUPPLIER".equalsIgnoreCase(u.getRole()))
                        .filter(u -> !u.getId().equals(buyer.getId()))
                        .ifPresent(suppliers::add);
            }

            if (suppliers.isEmpty()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Select at least one valid supplier");
            }
        } else {
            for (SupplierPreviewResponse match
                    : matchingSuppliers(category, location, areaFilter)) {
                userRepository.findById(match.supplierId())
                        .ifPresent(suppliers::add);
            }

            if (suppliers.isEmpty()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "No suppliers match this category and location. "
                                + "Try another location or pick suppliers manually.");
            }
        }

        BroadcastRequest broadcast = new BroadcastRequest();
        broadcast.setBuyer(buyer);
        broadcast.setMaterialName(materialName);
        broadcast.setCategory(category);
        broadcast.setQuantity(request.getQuantity());
        broadcast.setUnit(unit);
        broadcast.setConditionGrade(condition);
        broadcast.setLocation(location);
        broadcast.setAreaFilter(areaFilter);
        broadcast.setNeededBy(neededBy);
        broadcast.setNote(trimToNull(request.getNote()));
        broadcast.setStatus("OPEN");
        broadcast = broadcastRepository.save(broadcast);

        for (User supplier : suppliers) {
            BroadcastRecipient recipient = new BroadcastRecipient();
            recipient.setBroadcastRequest(broadcast);
            recipient.setSupplier(supplier);
            recipient.setStatus("SENT");
            recipientRepository.save(recipient);

            notificationService.notify(supplier,
                    buyer.getName() + " is looking for " + request.getQuantity()
                            + " " + unit + " of " + materialName
                            + " in " + location + ". Respond to the request.",
                    "BROADCAST", "/broadcast/incoming");
        }

        return toBroadcastResponse(broadcast);
    }

    public List<BroadcastResponse> mine(User buyer) {

        requireRole(buyer, "BUYER", "Only buyers can view their broadcast requests");

        return broadcastRepository
                .findByBuyerEmailOrderByCreatedAtDesc(buyer.getEmail())
                .stream()
                .map(this::toBroadcastResponse)
                .toList();
    }

    public List<IncomingBroadcastResponse> incoming(User supplier) {

        requireRole(supplier, "SUPPLIER",
                "Only suppliers can view incoming broadcast requests");

        return recipientRepository
                .findBySupplierEmailOrderByCreatedAtDesc(supplier.getEmail())
                .stream()
                .map(this::toIncomingResponse)
                .toList();
    }

    @Transactional
    public BroadcastRecipientResponse respond(User supplier, Long recipientId,
            BroadcastRespondRequest request) {

        requireRole(supplier, "SUPPLIER",
                "Only suppliers can respond to broadcast requests");

        BroadcastRecipient recipient = recipientRepository.findById(recipientId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Broadcast request not found"));

        if (!recipient.getSupplier().getId().equals(supplier.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This broadcast request was not sent to you");
        }

        BroadcastRequest broadcast = recipient.getBroadcastRequest();

        if (!"OPEN".equals(broadcast.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This broadcast request is no longer open");
        }

        if (!"SENT".equals(recipient.getStatus())
                && !"VIEWED".equals(recipient.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "You already responded to this request");
        }

        String raw = request.getStatus() == null
                ? ""
                : request.getStatus().trim().toUpperCase(Locale.ROOT);

        boolean accepted;
        if ("ACCEPT".equals(raw) || "ACCEPTED".equals(raw)) {
            accepted = true;
        } else if ("DECLINE".equals(raw) || "DECLINED".equals(raw)) {
            accepted = false;
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Status must be ACCEPTED or DECLINED");
        }

        Integer quoteQty = request.getQuoteQuantity();

        if (accepted && quoteQty != null && quoteQty <= 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Quote quantity must be positive");
        }

        recipient.setStatus(accepted ? "ACCEPTED" : "DECLINED");
        recipient.setQuoteQuantity(accepted ? quoteQty : null);
        recipient.setNote(trimToNull(request.getNote()));
        recipient.setRespondedAt(LocalDateTime.now());
        recipient = recipientRepository.save(recipient);

        String message = supplier.getName() + " "
                + (accepted ? "accepted" : "declined")
                + " your request for " + broadcast.getMaterialName()
                + (accepted && quoteQty != null
                        ? " with a quote of " + quoteQty + " " + broadcast.getUnit()
                        : "")
                + ".";

        notificationService.notify(broadcast.getBuyer(), message,
                "BROADCAST", "/broadcast/mine");

        return toRecipientResponse(recipient);
    }

    @Transactional
    public BroadcastResponse select(User buyer, Long recipientId) {

        requireRole(buyer, "BUYER",
                "Only buyers can select a broadcast supplier");

        BroadcastRecipient recipient = recipientRepository.findById(recipientId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Broadcast response not found"));

        BroadcastRequest broadcast = recipient.getBroadcastRequest();

        if (!broadcast.getBuyer().getId().equals(buyer.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You cannot change this broadcast request");
        }

        if (!"OPEN".equals(broadcast.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This broadcast request is already " + broadcast.getStatus());
        }

        if (!"ACCEPTED".equals(recipient.getStatus())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Select a supplier who accepted your request");
        }

        User supplier = recipient.getSupplier();

        List<Material> listings = activeListings(supplier).stream()
                .filter(m -> broadcast.getCategory().equalsIgnoreCase(m.getCategory()))
                .sorted(Comparator.comparingInt(Material::getAvailableQuantity).reversed())
                .toList();

        if (listings.isEmpty()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "The selected supplier has no active listing in this category right now");
        }

        Material listing = listings.get(0);

        int qty = recipient.getQuoteQuantity() != null && recipient.getQuoteQuantity() > 0
                ? recipient.getQuoteQuantity()
                : broadcast.getQuantity();

        if (qty <= 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Quantity must be positive");
        }

        if (qty > listing.getAvailableQuantity()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Supplier has only " + listing.getAvailableQuantity() + " "
                            + listing.getUnit() + " available");
        }

        String terms = broadcast.getNote() != null
                ? "Broadcast: " + broadcast.getNote()
                : "Broadcast request for " + broadcast.getQuantity() + " "
                        + broadcast.getUnit();

        Exchange exchange = exchangeService.createFromBroadcast(
                buyer, listing.getId(), qty, terms, recipient.getNote());

        broadcast.setStatus("FULFILLED");
        broadcast.setExchangeId(exchange.getId());
        broadcastRepository.save(broadcast);

        for (BroadcastRecipient other
                : recipientRepository.findByBroadcastRequestIdOrderByIdAsc(broadcast.getId())) {
            if (other.getId().equals(recipient.getId())) {
                continue;
            }
            if (!"DECLINED".equals(other.getStatus())) {
                other.setStatus("DECLINED");
                recipientRepository.save(other);
            }
        }

        notificationService.notify(buyer,
                "Supplier " + supplier.getName() + " selected for '"
                        + broadcast.getMaterialName() + "'. Exchange #"
                        + exchange.getId() + " was created. Go to Orders to schedule pickup.",
                "BROADCAST", "/orders");

        return toBroadcastResponse(broadcast);
    }

    public long openCount(User user) {

        if (user == null) {
            return 0;
        }

        if ("BUYER".equals(user.getRole())) {
            return broadcastRepository.countByBuyerEmailAndStatus(
                    user.getEmail(), "OPEN");
        }

        if ("SUPPLIER".equals(user.getRole())) {
            return recipientRepository.countBySupplierEmailAndStatus(
                    user.getEmail(), "SENT");
        }

        return 0;
    }

    /* ---------------- Helpers ---------------- */

    private BroadcastResponse toBroadcastResponse(BroadcastRequest broadcast) {

        List<BroadcastRecipientResponse> recipients = recipientRepository
                .findByBroadcastRequestIdOrderByIdAsc(broadcast.getId())
                .stream()
                .map(this::toRecipientResponse)
                .toList();

        return new BroadcastResponse(
                broadcast.getId(),
                broadcast.getBuyer().getId(),
                broadcast.getBuyer().getName(),
                broadcast.getMaterialName(),
                broadcast.getCategory(),
                broadcast.getQuantity(),
                broadcast.getUnit(),
                broadcast.getConditionGrade(),
                broadcast.getLocation(),
                broadcast.getAreaFilter(),
                broadcast.getNeededBy(),
                broadcast.getNote(),
                broadcast.getStatus(),
                broadcast.getExchangeId(),
                broadcast.getCreatedAt(),
                recipients);
    }

    private BroadcastRecipientResponse toRecipientResponse(BroadcastRecipient recipient) {

        User supplier = recipient.getSupplier();
        BusinessProfile profile = profileRepository
                .findByUserEmail(supplier.getEmail())
                .orElse(null);

        String business = profile != null ? profile.getOrganizationName() : null;
        String location = profile != null && profile.getServiceArea() != null
                && !profile.getServiceArea().isBlank()
                        ? profile.getServiceArea()
                        : null;

        return BroadcastRecipientResponse.from(recipient, business, location);
    }

    private IncomingBroadcastResponse toIncomingResponse(BroadcastRecipient recipient) {

        BroadcastRequest broadcast = recipient.getBroadcastRequest();

        return new IncomingBroadcastResponse(
                recipient.getId(),
                broadcast.getId(),
                broadcast.getBuyer().getName(),
                broadcast.getMaterialName(),
                broadcast.getCategory(),
                broadcast.getQuantity(),
                broadcast.getUnit(),
                broadcast.getConditionGrade(),
                broadcast.getLocation(),
                broadcast.getAreaFilter(),
                broadcast.getNeededBy(),
                broadcast.getNote(),
                recipient.getStatus(),
                recipient.getQuoteQuantity(),
                recipient.getNote(),
                recipient.getRespondedAt(),
                broadcast.getStatus(),
                broadcast.getCreatedAt());
    }

    private LocalDate parseDate(String value) {

        String raw = trimToNull(value);

        if (raw == null) {
            return null;
        }

        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Needed-by date must use YYYY-MM-DD");
        }
    }

    private void requireRole(User user, String role, String message) {
        if (user == null || !role.equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, message);
        }
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
