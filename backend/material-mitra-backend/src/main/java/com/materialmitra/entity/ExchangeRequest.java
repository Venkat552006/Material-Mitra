package com.materialmitra.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Buyer request for a quantity of a listing. Keeps the negotiation state.
 */
@Entity
@Table(name = "exchange_requests")
public class ExchangeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "listing_id", nullable = false)
    private Material listing;

    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @Column(name = "requested_qty", nullable = false)
    private Integer requestedQty;

    @Column(name = "proposed_terms", length = 1000)
    private String proposedTerms;

    /** PENDING, COUNTERED, ACCEPTED, REJECTED or CANCELLED. */
    private String status;

    @Column(name = "counter_qty")
    private Integer counterQty;

    @Column(name = "counter_terms", length = 1000)
    private String counterTerms;

    @Column(name = "supplier_note", length = 500)
    private String supplierNote;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public ExchangeRequest() {
    }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Material getListing() {
        return listing;
    }

    public void setListing(Material listing) {
        this.listing = listing;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public Integer getRequestedQty() {
        return requestedQty;
    }

    public void setRequestedQty(Integer requestedQty) {
        this.requestedQty = requestedQty;
    }

    public String getProposedTerms() {
        return proposedTerms;
    }

    public void setProposedTerms(String proposedTerms) {
        this.proposedTerms = proposedTerms;
    }

    public String getStatus() {
        return status == null ? "PENDING" : status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCounterQty() {
        return counterQty;
    }

    public void setCounterQty(Integer counterQty) {
        this.counterQty = counterQty;
    }

    public String getCounterTerms() {
        return counterTerms;
    }

    public void setCounterTerms(String counterTerms) {
        this.counterTerms = counterTerms;
    }

    public String getSupplierNote() {
        return supplierNote;
    }

    public void setSupplierNote(String supplierNote) {
        this.supplierNote = supplierNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
