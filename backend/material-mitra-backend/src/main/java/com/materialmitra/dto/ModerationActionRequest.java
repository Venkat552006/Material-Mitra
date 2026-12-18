package com.materialmitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ModerationActionRequest {

    /** APPROVE (flag is valid, remove listing) or DISMISS. */
    @NotBlank(message = "Action is required")
    private String action;

    @Size(max = 500, message = "Note must be 500 characters or less")
    private String note;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
