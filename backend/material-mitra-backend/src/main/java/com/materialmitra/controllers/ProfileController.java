package com.materialmitra.controllers;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ProfileResponse;
import com.materialmitra.dto.ProfileUpdateRequest;
import com.materialmitra.entity.BusinessProfile;
import com.materialmitra.entity.User;
import com.materialmitra.repository.BusinessProfileRepository;
import com.materialmitra.repository.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final BusinessProfileRepository profileRepository;

    public ProfileController(
            UserRepository userRepository,
            BusinessProfileRepository profileRepository) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @GetMapping
    public ProfileResponse getProfile(Authentication authentication) {

        User user = currentUser(authentication);
        BusinessProfile profile = profileRepository
                .findByUserEmail(user.getEmail())
                .orElse(null);

        return ProfileResponse.from(user, profile);
    }

    @PutMapping
    public ProfileResponse updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            Authentication authentication) {

        User user = currentUser(authentication);
        user.setName(request.getName().trim());

        String role = request.getRole();

        if (role != null && !role.isBlank()) {
            String normalized = role.trim().toUpperCase(Locale.ROOT);

            if (!"SUPPLIER".equals(normalized) && !"BUYER".equals(normalized)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Role can only change between SUPPLIER and BUYER");
            }

            if (!"VERIFIER".equals(user.getRole())) {
                user.setRole(normalized);
            }
        }

        userRepository.save(user);

        BusinessProfile profile = profileRepository
                .findByUserEmail(user.getEmail())
                .orElseGet(() -> new BusinessProfile(user));

        profile.setOrganizationName(trimToNull(request.getOrganizationName()));
        profile.setBusinessType(trimToNull(request.getBusinessType()));
        profile.setServiceArea(trimToNull(request.getServiceArea()));
        profile.setContactPhone(trimToNull(request.getContactPhone()));
        profileRepository.save(profile);

        return ProfileResponse.from(user, profile);
    }

    private User currentUser(Authentication authentication) {

        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED, "Authentication required"));
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
