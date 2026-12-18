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
import jakarta.persistence.Table;

@Entity
@Table(name = "handover_proofs")
public class HandoverProof {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "exchange_id", nullable = false, unique = true)
    private Exchange exchange;

    @Column(name = "supplier_qty")
    private Integer supplierQty;

    @Column(name = "buyer_qty")
    private Integer buyerQty;

    @Column(name = "final_qty")
    private Integer finalQty;

    @Column(name = "proof_url", length = 1000)
    private String proofUrl;

    @Column(length = 1000)
    private String note;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @ManyToOne
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    public HandoverProof() {
    }

    @PrePersist
    void prePersist() {
        if (confirmedAt == null) {
            confirmedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Exchange getExchange() {
        return exchange;
    }

    public void setExchange(Exchange exchange) {
        this.exchange = exchange;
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

    public Integer getFinalQty() {
        return finalQty;
    }

    public void setFinalQty(Integer finalQty) {
        this.finalQty = finalQty;
    }

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public User getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(User verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
