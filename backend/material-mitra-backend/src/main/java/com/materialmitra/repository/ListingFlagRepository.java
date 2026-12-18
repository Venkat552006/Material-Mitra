package com.materialmitra.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.ListingFlag;

public interface ListingFlagRepository extends JpaRepository<ListingFlag, Long> {

    List<ListingFlag> findByStatusOrderByCreatedAtDesc(String status);

    List<ListingFlag> findAllByOrderByCreatedAtDesc();

    boolean existsByListingId(Long listingId);

    boolean existsByListingIdAndReporterEmailAndStatus(Long listingId, String email, String status);

    List<ListingFlag> findByListingIdAndStatus(Long listingId, String status);
}
