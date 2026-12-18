package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.BusinessProfile;
import com.materialmitra.entity.User;

public record ProfileResponse(
        Long id,
        String name,
        String email,
        String role,
        String organizationName,
        String businessType,
        String serviceArea,
        String contactPhone,
        String verificationStatus,
        LocalDateTime joinedAt) {

    public static ProfileResponse from(User user, BusinessProfile profile) {
        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                profile != null ? profile.getOrganizationName() : null,
                profile != null ? profile.getBusinessType() : null,
                profile != null ? profile.getServiceArea() : null,
                profile != null ? profile.getContactPhone() : null,
                profile != null ? profile.getVerificationStatus() : "PENDING",
                user.getCreatedAt());
    }
}
