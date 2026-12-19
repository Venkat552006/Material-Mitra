package com.materialmitra.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record IncomingBroadcastResponse(
        Long recipientId,
        Long broadcastId,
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
        Integer quoteQuantity,
        String responseNote,
        LocalDateTime respondedAt,
        String broadcastStatus,
        LocalDateTime createdAt) {
}
