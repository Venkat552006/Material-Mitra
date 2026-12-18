package com.materialmitra.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.BusinessProfile;

public interface BusinessProfileRepository extends JpaRepository<BusinessProfile, Long> {

    Optional<BusinessProfile> findByUserEmail(String email);
}
