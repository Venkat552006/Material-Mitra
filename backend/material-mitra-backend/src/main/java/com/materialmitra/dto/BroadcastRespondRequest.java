package com.materialmitra.dto;

import jakarta.validation.constraints.Size;

public class BroadcastRespondRequest {

    /** ACCEPT or DECLINE (ACCEPTED / DECLINED also accepted). */
    private String status;

    private Integer quoteQuantity;

    @Size(max = 1000, message = "Note must be 1000 characters or less")
    private String note;

    public String getStatus() {
        return status;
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
}
