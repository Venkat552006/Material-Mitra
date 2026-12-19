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
import jakarta.persistence.Table;

/**
 * One supplier targeted by a broadcast request.
 */
@Entity
@Table(name = "broadcast_recipients")
public class BroadcastRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "broadcast_request_id", nullable = false)
    private BroadcastRequest broadcastRequest;

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private User supplier;

    /** SENT, VIEWED, ACCEPTED or DECLINED. */
    private String status;

    @Column(name = "quote_quantity")
    private Integer quoteQuantity;

    @Column(length = 1000)
    private String note;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public BroadcastRecipient() {
    }

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null || status.isBlank()) {
            status = "SENT";
        }
    }

    public Long getId() {
        return id;
    }

    public BroadcastRequest getBroadcastRequest() {
        return broadcastRequest;
    }

    public void setBroadcastRequest(BroadcastRequest broadcastRequest) {
        this.broadcastRequest = broadcastRequest;
    }

    public User getSupplier() {
        return supplier;
    }

    public void setSupplier(User supplier) {
        this.supplier = supplier;
    }

    public String getStatus() {
        return status == null ? "SENT" : status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getQuoteQuantity() {
        return quoteQuantity;
    }

    public void setQuoteQuantity(Integer quoteQuantity) {
        this.quoteQuantity = quoteQuantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
