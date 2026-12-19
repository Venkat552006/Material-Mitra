package com.materialmitra.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BroadcastResponse(
        Long id,
        Long buyerId,
        String buyerName,
        String materialName,
        String category,
        Integer quantity,
        String unit,
        String conditionGrade,
        String location,
        String areaFilter,
        LocalDate neededBy,
        String note,
        String status,
        Long exchangeId,
        LocalDateTime createdAt,
        List<BroadcastRecipientResponse> recipients) {
}
