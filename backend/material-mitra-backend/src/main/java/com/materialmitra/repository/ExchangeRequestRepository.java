package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.ExchangeRequest;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findByBuyerEmailOrderByCreatedAtDesc(String email);

    List<ExchangeRequest> findByListingOwnerEmailOrderByCreatedAtDesc(String email);

    List<ExchangeRequest> findByListingIdOrderByCreatedAtDesc(Long listingId);

    List<ExchangeRequest> findAllByOrderByCreatedAtDesc();

    boolean existsByListingId(Long listingId);
}
