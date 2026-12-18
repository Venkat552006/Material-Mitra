package com.materialmitra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ScheduleRequest {

    @NotBlank(message = "Pickup slot is required")
    @Size(max = 120, message = "Pickup slot must be 120 characters or less")
    private String pickupSlot;

    public String getPickupSlot() {
        return pickupSlot;
    }

    public void setPickupSlot(String pickupSlot) {
        this.pickupSlot = pickupSlot;
    }
}
