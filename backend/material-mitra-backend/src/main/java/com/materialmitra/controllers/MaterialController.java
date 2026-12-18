package com.materialmitra.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.dto.ApiPage;
import com.materialmitra.dto.FlagRequest;
import com.materialmitra.dto.FlagResponse;
import com.materialmitra.dto.MaterialRequest;
import com.materialmitra.dto.MaterialResponse;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.MaterialService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final MaterialService materialService;
    private final UserRepository userRepository;

    public MaterialController(
            MaterialService materialService,
            UserRepository userRepository) {

        this.materialService = materialService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiPage<MaterialResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) Integer minQuantity,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String pickup,
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {

        return materialService.search(q, category, type, condition,
                minQuantity, location, pickup, sort, page, size);
    }

    @GetMapping("/my-listings")
    public List<MaterialResponse> getMyListings(Authentication authentication) {

        return materialService.getMyListings(currentUser(authentication));
    }

    @GetMapping("/search")
    public List<MaterialResponse> searchLegacy(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type) {

        return materialService.search(name, category, type, null, null,
                null, null, "newest", 0, 50).content();
    }

    @GetMapping("/{id}")
    public MaterialResponse getMaterialById(@PathVariable Long id) {
        return materialService.get(id);
    }

    @PostMapping
    public ResponseEntity<MaterialResponse> createMaterial(
            @Valid @RequestBody MaterialRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                materialService.create(currentUser(authentication), request));
    }

    @PutMapping("/{id}")
    public MaterialResponse updateMaterial(
            @PathVariable Long id,
            @Valid @RequestBody MaterialRequest request,
            Authentication authentication) {

        return materialService.update(currentUser(authentication), id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteMaterial(
            @PathVariable Long id,
            Authentication authentication) {

        return Map.of("message",
                materialService.delete(currentUser(authentication), id));
    }

    @PostMapping("/{id}/flags")
    public ResponseEntity<FlagResponse> flagListing(
            @PathVariable Long id,
            @Valid @RequestBody FlagRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                materialService.flag(currentUser(authentication), id, request));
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
