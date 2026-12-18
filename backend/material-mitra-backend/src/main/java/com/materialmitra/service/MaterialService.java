package com.materialmitra.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ApiPage;
import com.materialmitra.dto.FlagRequest;
import com.materialmitra.dto.FlagResponse;
import com.materialmitra.dto.MaterialRequest;
import com.materialmitra.dto.MaterialResponse;
import com.materialmitra.dto.ModerationActionRequest;
import com.materialmitra.entity.ExchangeRequest;
import com.materialmitra.entity.ListingFlag;
import com.materialmitra.entity.Material;
import com.materialmitra.entity.RequestEvent;
import com.materialmitra.entity.User;
import com.materialmitra.repository.ExchangeRequestRepository;
import com.materialmitra.repository.ListingFlagRepository;
import com.materialmitra.repository.MaterialRepository;
import com.materialmitra.repository.RequestEventRepository;

@Service
public class MaterialService {

    public static final Set<String> CATEGORIES = Set.of(
            "WOOD", "METAL", "PLASTIC", "TEXTILE", "PACKAGING",
            "EQUIPMENT", "FIXTURES", "PAPER", "GLASS", "OTHER");

    public static final Set<String> CONDITIONS = Set.of(
            "NEW", "GOOD", "FAIR", "POOR", "RECYCLED");

    private static final List<String> DISALLOWED_WORDS = List.of(
            "hazardous", "explosive", "radioactive", "asbestos",
            "toxic waste", "flammable", "illegal", "weapon",
            "narcotic", "corrosive");

    private final MaterialRepository materialRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ListingFlagRepository flagRepository;
    private final RequestEventRepository eventRepository;
    private final NotificationService notificationService;

    public MaterialService(
            MaterialRepository materialRepository,
            ExchangeRequestRepository requestRepository,
            ListingFlagRepository flagRepository,
            RequestEventRepository eventRepository,
            NotificationService notificationService) {

        this.materialRepository = materialRepository;
        this.requestRepository = requestRepository;
        this.flagRepository = flagRepository;
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
    }

    public ApiPage<MaterialResponse> search(
            String q,
            String category,
            String type,
            String condition,
            Integer minQuantity,
            String location,
            String pickup,
            String sort,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        Sort sortSpec = switch (sort == null ? "newest" : sort.toLowerCase(Locale.ROOT)) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "quantity" -> Sort.by(Sort.Direction.DESC, "availableQuantity");
            case "relevance" -> Sort.by(Sort.Direction.ASC, "name");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        Page<Material> result = materialRepository.searchPublic(
                normalize(q),
                normalize(category),
                normalize(type),
                normalize(condition),
                minQuantity,
                normalize(location),
                normalize(pickup),
                PageRequest.of(safePage, safeSize, sortSpec));

        return ApiPage.of(result.map(MaterialResponse::from));
    }

    public MaterialResponse get(Long id) {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        return MaterialResponse.from(material);
    }

    public List<MaterialResponse> getMyListings(User user) {

        return materialRepository
                .findByOwnerEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(MaterialResponse::from)
                .toList();
    }

    @Transactional
    public MaterialResponse create(User user, MaterialRequest request) {

        if (!"SUPPLIER".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Only suppliers can create listings");
        }

        Material material = new Material();
        applyRequest(material, request);
        material.setOwner(user);
        material.setStatus("ACTIVE");
        material.setReservedQuantity(0);
        material.setAvailableQuantity(material.getQuantity());

        return MaterialResponse.from(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponse update(User user, Long id, MaterialRequest request) {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (!material.getOwner().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You cannot update this listing");
        }

        if ("REMOVED".equals(material.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Removed listings cannot be edited");
        }

        if ("FLAGGED".equals(material.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing is under review and cannot be edited");
        }

        int reserved = material.getReservedQuantity();

        if (reserved > 0 && !request.getQuantity().equals(material.getQuantity())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Quantity is locked by accepted requests");
        }

        if (request.getQuantity() < reserved) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Quantity cannot be less than the reserved quantity ("
                            + reserved + ")");
        }

        applyRequest(material, request);

        int available = material.getQuantity() - reserved;
        material.setAvailableQuantity(available);
        material.setStatus(available == 0 && reserved > 0 ? "RESERVED" : "ACTIVE");

        return MaterialResponse.from(materialRepository.save(material));
    }

    @Transactional
    public String delete(User user, Long id) {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (!material.getOwner().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You cannot delete this listing");
        }

        if (material.getReservedQuantity() > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing has accepted quantity that is locked");
        }

        boolean hasRequests = requestRepository.existsByListingId(id);
        boolean hasFlags = flagRepository.existsByListingId(id);

        if (!hasRequests && !hasFlags) {
            materialRepository.delete(material);
            return "Listing deleted";
        }

        // Keep the record for audit history and cancel open requests.
        for (ExchangeRequest request : requestRepository.findByListingIdOrderByCreatedAtDesc(id)) {
            if ("PENDING".equals(request.getStatus())
                    || "COUNTERED".equals(request.getStatus())) {
                request.setStatus("CANCELLED");
                requestRepository.save(request);
                eventRepository.save(new RequestEvent(
                        request, user, "CANCELLED", request.getRequestedQty(),
                        null, "Listing removed by supplier"));
                notificationService.notify(request.getBuyer(),
                        "Listing '" + material.getName()
                                + "' was removed. Your request was cancelled.",
                        "REQUEST", "/orders");
            }
        }

        material.setStatus("REMOVED");
        materialRepository.save(material);

        return "Listing removed";
    }

    @Transactional
    public FlagResponse flag(User reporter, Long listingId, FlagRequest request) {

        Material listing = materialRepository.findById(listingId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Listing not found"));

        if (listing.getOwner().getId().equals(reporter.getId())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "You cannot report your own listing");
        }

        if ("REMOVED".equals(listing.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing is already removed");
        }

        if ("FLAGGED".equals(listing.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This listing is already under review");
        }

        if (flagRepository.existsByListingIdAndReporterEmailAndStatus(
                listingId, reporter.getEmail(), "OPEN")) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "You already reported this listing");
        }

        ListingFlag flag = new ListingFlag();
        flag.setListing(listing);
        flag.setReporter(reporter);
        flag.setReason(request.getReason().trim());
        flag.setDetails(trimToNull(request.getDetails()));
        flag.setStatus("OPEN");
        flagRepository.save(flag);

        listing.setStatus("FLAGGED");
        materialRepository.save(listing);

        notificationService.notify(listing.getOwner(),
                "Your listing '" + listing.getName()
                        + "' was flagged for review.",
                "FLAG", "/my-listings");
        notificationService.notifyVerifiers(
                "New flag on listing '" + listing.getName() + "': "
                        + flag.getReason(),
                "FLAG", "/moderation");

        return FlagResponse.from(flag);
    }

    public List<FlagResponse> listFlags(User user, String status) {

        requireVerifier(user);

        List<ListingFlag> flags = (status == null || status.isBlank())
                ? flagRepository.findAllByOrderByCreatedAtDesc()
                : flagRepository.findByStatusOrderByCreatedAtDesc(
                        status.trim().toUpperCase(Locale.ROOT));

        return flags.stream().map(FlagResponse::from).toList();
    }

    @Transactional
    public FlagResponse resolveFlag(User verifier, Long flagId,
            ModerationActionRequest request) {

        requireVerifier(verifier);

        ListingFlag flag = flagRepository.findById(flagId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Flag not found"));

        if (!"OPEN".equals(flag.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This flag is already resolved");
        }

        String action = request.getAction().trim().toUpperCase(Locale.ROOT);
        Material listing = flag.getListing();

        if ("APPROVE".equals(action)) {
            flag.setStatus("APPROVED");
            listing.setStatus("REMOVED");
            materialRepository.save(listing);

            for (ExchangeRequest req : requestRepository
                    .findByListingIdOrderByCreatedAtDesc(listing.getId())) {
                if ("PENDING".equals(req.getStatus())
                        || "COUNTERED".equals(req.getStatus())) {
                    req.setStatus("CANCELLED");
                    requestRepository.save(req);
                    eventRepository.save(new RequestEvent(
                            req, verifier, "CANCELLED", req.getRequestedQty(),
                            null, "Listing removed after moderation review"));
                    notificationService.notify(req.getBuyer(),
                            "Listing '" + listing.getName()
                                    + "' was removed by a verifier. Your request was cancelled.",
                            "MODERATION", "/orders");
                }
            }

            notificationService.notify(listing.getOwner(),
                    "Your listing '" + listing.getName()
                            + "' was removed after moderation review.",
                    "MODERATION", "/my-listings");
        } else if ("DISMISS".equals(action)) {
            flag.setStatus("DISMISSED");

            boolean otherOpen = flagRepository
                    .findByListingIdAndStatus(listing.getId(), "OPEN")
                    .stream()
                    .anyMatch(other -> !other.getId().equals(flag.getId()));

            if (!otherOpen && "FLAGGED".equals(listing.getStatus())) {
                int available = listing.getAvailableQuantity();
                listing.setStatus(available == 0 ? "RESERVED" : "ACTIVE");
                materialRepository.save(listing);
            }
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Action must be APPROVE or DISMISS");
        }

        flag.setResolutionNote(trimToNull(request.getNote()));
        flag.setResolvedBy(verifier);
        flag.setResolvedAt(LocalDateTime.now());
        flagRepository.save(flag);

        notificationService.notify(flag.getReporter(),
                "Your report on '" + listing.getName() + "' was "
                        + ("APPROVED".equals(flag.getStatus())
                                ? "accepted. The listing was removed."
                                : "reviewed and dismissed."),
                "MODERATION", "/browse-materials");

        return FlagResponse.from(flag);
    }

    private void applyRequest(Material material, MaterialRequest request) {

        String name = request.getName().trim();
        String category = request.getCategory().trim().toUpperCase(Locale.ROOT);
        String condition = request.getCondition().trim().toUpperCase(Locale.ROOT);
        String type = request.getType().trim().toUpperCase(Locale.ROOT);
        String unit = request.getUnit().trim();

        if (!CATEGORIES.contains(category)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Category must be one of " + CATEGORIES);
        }

        if (!CONDITIONS.contains(condition)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Condition must be one of " + CONDITIONS);
        }

        if (!"SELL".equals(type) && !"DONATE".equals(type)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Type must be SELL or DONATE");
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Quantity must be positive");
        }

        if (unit.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unit is required");
        }

        double price = 0.0;

        if ("SELL".equals(type)) {
            if (request.getPrice() == null || request.getPrice() <= 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Selling price must be greater than zero");
            }
            price = request.getPrice();
        }

        String combined = (name + " " + nullToEmpty(request.getDescription())
                + " " + nullToEmpty(request.getComposition())
                + " " + nullToEmpty(request.getCategory()))
                .toLowerCase(Locale.ROOT);

        for (String word : DISALLOWED_WORDS) {
            if (combined.contains(word)) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Hazardous or restricted materials are not allowed on this platform");
            }
        }

        material.setName(name);
        material.setDescription(trimToNull(request.getDescription()));
        material.setCategory(category);
        material.setType(type);
        material.setPrice(price);
        material.setQuantity(request.getQuantity());
        material.setUnit(unit);
        material.setCondition(condition);
        material.setComposition(trimToNull(request.getComposition()));
        material.setDimensions(trimToNull(request.getDimensions()));
        material.setPickupWindow(trimToNull(request.getPickupWindow()));
        material.setLocation(trimToNull(request.getLocation()));
        material.setImageUrl(trimToNull(request.getImageUrl()));
    }

    private void requireVerifier(User user) {
        if (!"VERIFIER".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This action requires the VERIFIER role");
        }
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
