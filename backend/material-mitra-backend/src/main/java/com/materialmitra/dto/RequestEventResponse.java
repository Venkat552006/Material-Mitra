package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.RequestEvent;

public record RequestEventResponse(
        Long id,
        String action,
        String actorName,
        String actorRole,
        Integer quantity,
        String terms,
        String note,
        LocalDateTime createdAt) {

    public static RequestEventResponse from(RequestEvent e) {
        return new RequestEventResponse(
                e.getId(),
                e.getAction(),
                e.getActor() != null ? e.getActor().getName() : "System",
                e.getActor() != null ? e.getActor().getRole() : null,
                e.getQuantity(),
                e.getTerms(),
                e.getNote(),
                e.getCreatedAt());
    }
}
