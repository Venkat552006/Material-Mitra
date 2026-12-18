package com.materialmitra.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class HandoverRequest {

    @NotNull(message = "Confirmed quantity is required")
    @Min(value = 1, message = "Confirmed quantity must be positive")
    private Integer quantity;

    @Size(max = 1000, message = "Proof URL must be 1000 characters or less")
    private String proofUrl;

    @Size(max = 1000, message = "Note must be 1000 characters or less")
    private String note;

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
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
}
