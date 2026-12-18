package com.materialmitra.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RequestActionRequest {

    /**
     * ACCEPT, REJECT, COUNTER (supplier) or ACCEPT_COUNTER, CANCEL (buyer).
     */
    @NotBlank(message = "Action is required")
    private String action;

    @Min(value = 1, message = "Quantity must be positive")
    private Integer quantity;

    @Size(max = 1000, message = "Terms must be 1000 characters or less")
    private String terms;

    @Size(max = 500, message = "Note must be 500 characters or less")
    private String note;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getTerms() {
        return terms;
    }

    public void setTerms(String terms) {
        this.terms = terms;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
