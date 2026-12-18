package com.materialmitra.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.FlagResponse;
import com.materialmitra.dto.ModerationActionRequest;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.ExchangeService;
import com.materialmitra.service.MaterialService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/moderation")
public class ModerationController {

    private final MaterialService materialService;
    private final ExchangeService exchangeService;
    private final UserRepository userRepository;

    public ModerationController(
            MaterialService materialService,
            ExchangeService exchangeService,
            UserRepository userRepository) {

        this.materialService = materialService;
        this.exchangeService = exchangeService;
        this.userRepository = userRepository;
    }

    @GetMapping("/flags")
    public List<FlagResponse> flags(
            @RequestParam(required = false) String status,
            Authentication authentication) {

        return materialService.listFlags(currentUser(authentication), status);
    }

    @PatchMapping("/flags/{id}")
    public FlagResponse resolveFlag(
            @PathVariable Long id,
            @Valid @RequestBody ModerationActionRequest request,
            Authentication authentication) {

        return materialService.resolveFlag(
                currentUser(authentication), id, request);
    }

    @GetMapping("/exchanges")
    public List<ExchangeResponse> exchanges(Authentication authentication) {

        return exchangeService.listForModeration(currentUser(authentication));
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
}
