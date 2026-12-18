package com.materialmitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FlagRequest {

    @NotBlank(message = "Reason is required")
    @Size(max = 200, message = "Reason must be 200 characters or less")
    private String reason;

    @Size(max = 1000, message = "Details must be 1000 characters or less")
    private String details;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
