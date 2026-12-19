package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.BroadcastRecipient;

public record BroadcastRecipientResponse(
        Long id,
        Long supplierId,
        String supplierName,
        String supplierBusiness,
        String supplierLocation,
        String status,
        Integer quoteQuantity,
        String note,
        LocalDateTime respondedAt) {

    public static BroadcastRecipientResponse from(
            BroadcastRecipient recipient, String business, String location) {

        return new BroadcastRecipientResponse(
                recipient.getId(),
                recipient.getSupplier().getId(),
                recipient.getSupplier().getName(),
                business,
                location,
                recipient.getStatus(),
                recipient.getQuoteQuantity(),
                recipient.getNote(),
                recipient.getRespondedAt());
    }
}
