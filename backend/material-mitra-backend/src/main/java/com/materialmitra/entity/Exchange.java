package com.materialmitra.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Accepted request with a collection slot and handover state.
 */
@Entity
@Table(name = "exchanges")
public class Exchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private ExchangeRequest request;

    @ManyToOne
    @JoinColumn(name = "listing_id", nullable = false)
    private Material listing;

    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private User supplier;

    @Column(name = "agreed_qty", nullable = false)
    private Integer agreedQty;

    @Column(name = "pickup_slot")
    private String pickupSlot;

    /** SCHEDULED, HANDOVER_PENDING, COMPLETED, DISPUTED or CANCELLED. */
    private String status;

    @Column(name = "supplier_confirmed")
    private Boolean supplierConfirmed;

    @Column(name = "buyer_confirmed")
    private Boolean buyerConfirmed;

    @Column(name = "supplier_qty")
    private Integer supplierQty;

    @Column(name = "buyer_qty")
    private Integer buyerQty;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Exchange() {
    }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "SCHEDULED";
        }
        if (supplierConfirmed == null) {
            supplierConfirmed = false;
        }
        if (buyerConfirmed == null) {
            buyerConfirmed = false;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ExchangeRequest getRequest() {
        return request;
    }

    public void setRequest(ExchangeRequest request) {
        this.request = request;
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

    public User getSupplier() {
        return supplier;
    }

    public void setSupplier(User supplier) {
        this.supplier = supplier;
    }

    public Integer getAgreedQty() {
        return agreedQty;
    }

    public void setAgreedQty(Integer agreedQty) {
        this.agreedQty = agreedQty;
    }

    public String getPickupSlot() {
        return pickupSlot;
    }

    public void setPickupSlot(String pickupSlot) {
        this.pickupSlot = pickupSlot;
    }

    public String getStatus() {
        return status == null ? "SCHEDULED" : status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getSupplierConfirmed() {
        return supplierConfirmed != null && supplierConfirmed;
    }

    public void setSupplierConfirmed(Boolean supplierConfirmed) {
        this.supplierConfirmed = supplierConfirmed;
    }

    public Boolean getBuyerConfirmed() {
        return buyerConfirmed != null && buyerConfirmed;
    }

    public void setBuyerConfirmed(Boolean buyerConfirmed) {
        this.buyerConfirmed = buyerConfirmed;
    }

    public Integer getSupplierQty() {
        return supplierQty;
    }

    public void setSupplierQty(Integer supplierQty) {
        this.supplierQty = supplierQty;
    }

    public Integer getBuyerQty() {
        return buyerQty;
    }

    public void setBuyerQty(Integer buyerQty) {
        this.buyerQty = buyerQty;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
