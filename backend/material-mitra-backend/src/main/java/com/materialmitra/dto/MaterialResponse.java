package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.Material;

public record MaterialResponse(
        Long id,
        String name,
        String description,
        String category,
        String type,
        Double price,
        Integer quantity,
        Integer availableQuantity,
        Integer reservedQuantity,
        String unit,
        String condition,
        String composition,
        String dimensions,
        String pickupWindow,
        String location,
        String imageUrl,
        String status,
        Long ownerId,
        String ownerName,
        String ownerRole,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static MaterialResponse from(Material m) {

        return new MaterialResponse(
                m.getId(),
                m.getName(),
                m.getDescription(),
                m.getCategory(),
                m.getType(),
                m.getPrice(),
                m.getQuantity(),
                m.getAvailableQuantity(),
                m.getReservedQuantity(),
                m.getUnit(),
                m.getCondition(),
                m.getComposition(),
                m.getDimensions(),
                m.getPickupWindow(),
                m.getLocation(),
                m.getImageUrl(),
                m.getStatus(),
                m.getOwner().getId(),
                m.getOwner().getName(),
                m.getOwner().getRole(),
                m.getCreatedAt(),
                m.getUpdatedAt());
    }
}
