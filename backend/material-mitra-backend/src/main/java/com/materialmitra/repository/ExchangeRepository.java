package com.materialmitra.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.Exchange;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);

    List<Exchange> findByBuyerEmailOrderByCreatedAtDesc(String email);

    List<Exchange> findBySupplierEmailOrderByCreatedAtDesc(String email);

    List<Exchange> findByStatusOrderByCreatedAtDesc(String status);

    List<Exchange> findAllByOrderByCreatedAtDesc();
}
