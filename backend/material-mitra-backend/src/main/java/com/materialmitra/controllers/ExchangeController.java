package com.materialmitra.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ExchangeResponse;
import com.materialmitra.dto.HandoverRequest;
import com.materialmitra.dto.RequestActionRequest;
import com.materialmitra.dto.RequestCreateRequest;
import com.materialmitra.dto.RequestResponse;
import com.materialmitra.dto.ScheduleRequest;
import com.materialmitra.dto.VerifyExchangeRequest;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.ExchangeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final UserRepository userRepository;

    public ExchangeController(
            ExchangeService exchangeService,
            UserRepository userRepository) {

        this.exchangeService = exchangeService;
        this.userRepository = userRepository;
    }

    @PostMapping("/materials/{id}/requests")
    public ResponseEntity<RequestResponse> createRequest(
            @PathVariable Long id,
            @Valid @RequestBody RequestCreateRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                exchangeService.createRequest(currentUser(authentication),
                        id, request));
    }

    @GetMapping("/requests/incoming")
    public List<RequestResponse> incoming(Authentication authentication) {
        return exchangeService.listIncoming(currentUser(authentication));
    }

    @GetMapping("/requests/outgoing")
    public List<RequestResponse> outgoing(Authentication authentication) {
        return exchangeService.listOutgoing(currentUser(authentication));
    }

    @GetMapping("/requests")
    public Map<String, List<RequestResponse>> allRequests(
            Authentication authentication) {

        User user = currentUser(authentication);

        return Map.of(
                "incoming", exchangeService.listIncoming(user),
                "outgoing", exchangeService.listOutgoing(user));
    }

    @PatchMapping("/exchange-requests/{id}")
    public RequestResponse actOnRequest(
            @PathVariable Long id,
            @Valid @RequestBody RequestActionRequest request,
            Authentication authentication) {

        return exchangeService.actOnRequest(
                currentUser(authentication), id, request);
    }

    @GetMapping("/exchanges")
    public List<ExchangeResponse> exchanges(Authentication authentication) {
        return exchangeService.listExchanges(currentUser(authentication));
    }

    @GetMapping("/exchanges/{id}")
    public ExchangeResponse exchange(
            @PathVariable Long id,
            Authentication authentication) {

        return exchangeService.getExchange(currentUser(authentication), id);
    }

    @PostMapping("/exchanges/{id}/schedule")
    public ExchangeResponse schedule(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleRequest request,
            Authentication authentication) {

        return exchangeService.schedule(
                currentUser(authentication), id, request);
    }

    @PostMapping("/exchanges/{id}/handover")
    public ResponseEntity<ExchangeResponse> handover(
            @PathVariable Long id,
            @Valid @RequestBody HandoverRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                exchangeService.handover(
                        currentUser(authentication), id, request));
    }

    @PostMapping("/exchanges/{id}/verify")
    public ExchangeResponse verify(
            @PathVariable Long id,
            @Valid @RequestBody VerifyExchangeRequest request,
            Authentication authentication) {

        return exchangeService.verifyExchange(
                currentUser(authentication), id, request);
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
