package com.materialmitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IssueReportStatusRequest {

    /** UNDER_REVIEW, RESOLVED or REJECTED. */
    @NotBlank(message = "Status is required")
    private String status;

    @Size(max = 1000, message = "Note must be 1000 characters or less")
    private String note;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
