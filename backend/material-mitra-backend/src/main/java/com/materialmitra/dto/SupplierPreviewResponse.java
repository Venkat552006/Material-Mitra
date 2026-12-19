package com.materialmitra.dto;

public record SupplierPreviewResponse(
        Long supplierId,
        String supplierName,
        String businessName,
        String location,
        long activeListingCount,
        boolean alreadySelected) {
}
