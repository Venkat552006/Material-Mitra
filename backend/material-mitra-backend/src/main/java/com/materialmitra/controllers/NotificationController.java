package com.materialmitra.controllers;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.materialmitra.ApiException;
import com.materialmitra.entity.User;
import com.materialmitra.repository.UserRepository;
import com.materialmitra.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository) {

        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Map<String, Object> list(Authentication authentication) {

        User user = currentUser(authentication);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("unread", notificationService.unreadCount(user));
        body.put("items", notificationService.list(user));

        return body;
    }

    @PatchMapping("/{id}/read")
    public Map<String, String> markRead(
            @PathVariable Long id,
            Authentication authentication) {

        notificationService.markRead(currentUser(authentication), id);
        return Map.of("message", "Notification marked as read");
    }

    @PatchMapping("/read-all")
    public Map<String, String> markAllRead(Authentication authentication) {

        notificationService.markAllRead(currentUser(authentication));
        return Map.of("message", "All notifications marked as read");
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
