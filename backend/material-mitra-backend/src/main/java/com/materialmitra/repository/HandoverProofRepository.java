package com.materialmitra.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.materialmitra.entity.HandoverProof;

public interface HandoverProofRepository extends JpaRepository<HandoverProof, Long> {

    Optional<HandoverProof> findByExchangeId(Long exchangeId);
}
