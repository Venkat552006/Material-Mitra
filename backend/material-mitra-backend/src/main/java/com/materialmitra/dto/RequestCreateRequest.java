package com.materialmitra.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RequestCreateRequest {

    @NotNull(message = "Requested quantity is required")
    @Min(value = 1, message = "Requested quantity must be positive")
    private Integer requestedQty;

    @Size(max = 1000, message = "Terms must be 1000 characters or less")
    private String proposedTerms;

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
}
