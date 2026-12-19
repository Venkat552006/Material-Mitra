package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.BroadcastRequest;

public interface BroadcastRequestRepository extends JpaRepository<BroadcastRequest, Long> {

    List<BroadcastRequest> findByBuyerEmailOrderByCreatedAtDesc(String email);

    long countByBuyerEmailAndStatus(String email, String status);
}
