package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByUserEmailOrderByCreatedAtDesc(String email);

    List<Notification> findByUserEmailAndReadFalse(String email);

    long countByUserEmailAndReadFalse(String email);
}
