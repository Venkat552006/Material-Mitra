package com.materialmitra.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RequestResponse(
        Long id,
        Long listingId,
        String listingName,
        String listingCategory,
        String listingUnit,
        String listingImageUrl,
        Long supplierId,
        String supplierName,
        Long buyerId,
        String buyerName,
        String buyerEmail,
        Integer requestedQty,
        String proposedTerms,
        String status,
        Integer counterQty,
        String counterTerms,
        String supplierNote,
        Integer agreedQty,
        Long exchangeId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<RequestEventResponse> history) {
}
