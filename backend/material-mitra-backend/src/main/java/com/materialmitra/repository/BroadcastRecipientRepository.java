package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.BroadcastRecipient;

public interface BroadcastRecipientRepository extends JpaRepository<BroadcastRecipient, Long> {

    List<BroadcastRecipient> findByBroadcastRequestIdOrderByIdAsc(Long broadcastRequestId);

    List<BroadcastRecipient> findBySupplierEmailOrderByCreatedAtDesc(String email);

    boolean existsByBroadcastRequestIdAndSupplierId(Long broadcastRequestId, Long supplierId);

    long countBySupplierEmailAndStatus(String email, String status);
}
