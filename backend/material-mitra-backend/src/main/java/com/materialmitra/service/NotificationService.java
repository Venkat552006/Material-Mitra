package com.materialmitra.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.materialmitra.ApiException;
import com.materialmitra.dto.NotificationResponse;
import com.materialmitra.entity.Notification;
import com.materialmitra.entity.User;
import com.materialmitra.repository.NotificationRepository;
import com.materialmitra.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void notify(User user, String message, String type, String link) {

        if (user == null) {
            return;
        }

        notificationRepository.save(
                new Notification(user, message, type, link));
    }

    @Transactional
    public void notifyVerifiers(String message, String type, String link) {

        for (User verifier : userRepository.findByRoleIgnoreCase("VERIFIER")) {
            notify(verifier, message, type, link);
        }
    }

    public List<NotificationResponse> list(User user) {

        return notificationRepository
                .findTop50ByUserEmailOrderByCreatedAtDesc(user.getEmail())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    public long unreadCount(User user) {
        return notificationRepository
                .countByUserEmailAndReadFalse(user.getEmail());
    }

    @Transactional
    public void markRead(User user, Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN, "You cannot change this notification");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllRead(User user) {

        List<Notification> unread = notificationRepository
                .findByUserEmailAndReadFalse(user.getEmail());

        for (Notification notification : unread) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(unread);
    }
}
