package com.materialmitra.dto;

import java.time.LocalDateTime;

public record ExchangeResponse(
        Long id,
        Long requestId,
        Long listingId,
        String listingName,
        String listingUnit,
        String listingCategory,
        String listingImageUrl,
        Long supplierId,
        String supplierName,
        Long buyerId,
        String buyerName,
        Integer agreedQty,
        String pickupSlot,
        String status,
        boolean supplierConfirmed,
        boolean buyerConfirmed,
        Integer supplierQty,
        Integer buyerQty,
        Integer finalQty,
        String proofUrl,
        String proofNote,
        LocalDateTime confirmedAt,
        String verifiedByName,
        LocalDateTime verifiedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
