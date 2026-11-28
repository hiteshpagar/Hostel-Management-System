package com.hms.modules.complaint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AssignComplaintRequest {

    @NotNull(message = "Staff user ID is required")
    private Long staffUserId;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    public AssignComplaintRequest() {
    }

    public AssignComplaintRequest(Long staffUserId, String notes) {
        this.staffUserId = staffUserId;
        this.notes = notes;
    }

    public Long getStaffUserId() {
        return staffUserId;
    }

    public void setStaffUserId(Long staffUserId) {
        this.staffUserId = staffUserId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
