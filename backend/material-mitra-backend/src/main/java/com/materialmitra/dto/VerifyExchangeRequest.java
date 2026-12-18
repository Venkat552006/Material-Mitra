package com.materialmitra.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VerifyExchangeRequest {

    @NotNull(message = "Verified quantity is required")
    @Min(value = 1, message = "Verified quantity must be positive")
    private Integer quantity;

    @Size(max = 500, message = "Note must be 500 characters or less")
    private String note;

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
