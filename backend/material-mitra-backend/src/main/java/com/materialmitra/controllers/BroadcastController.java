package com.materialmitra.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.BroadcastCreateRequest;
import com.materialmitra.dto.BroadcastRecipientResponse;
import com.materialmitra.dto.BroadcastRespondRequest;
import com.materialmitra.dto.BroadcastResponse;
import com.materialmitra.dto.IncomingBroadcastResponse;
import com.materialmitra.dto.SupplierPreviewResponse;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.BroadcastService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/broadcasts")
public class BroadcastController {

    private final BroadcastService broadcastService;
    private final UserRepository userRepository;

    public BroadcastController(
            BroadcastService broadcastService,
            UserRepository userRepository) {

        this.broadcastService = broadcastService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<BroadcastResponse> create(
            @Valid @RequestBody BroadcastCreateRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                broadcastService.create(currentUser(authentication), request));
    }

    @GetMapping("/suppliers-preview")
    public List<SupplierPreviewResponse> preview(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String area,
            Authentication authentication) {

        return broadcastService.previewSuppliers(
                currentUser(authentication), category, location, area);
    }

    @GetMapping("/mine")
    public List<BroadcastResponse> mine(Authentication authentication) {
        return broadcastService.mine(currentUser(authentication));
    }

    @GetMapping("/incoming")
    public List<IncomingBroadcastResponse> incoming(Authentication authentication) {
        return broadcastService.incoming(currentUser(authentication));
    }

    @PutMapping("/recipients/{id}/respond")
    public BroadcastRecipientResponse respond(
            @PathVariable Long id,
            @Valid @RequestBody BroadcastRespondRequest request,
            Authentication authentication) {

        return broadcastService.respond(currentUser(authentication), id, request);
    }

    @PostMapping("/recipients/{id}/select")
    public BroadcastResponse select(
            @PathVariable Long id,
            Authentication authentication) {

        return broadcastService.select(currentUser(authentication), id);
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
