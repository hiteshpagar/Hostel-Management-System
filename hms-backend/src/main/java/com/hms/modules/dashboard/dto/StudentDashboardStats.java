package com.hms.modules.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StudentDashboardStats {

    private Long studentId;
    private String fullName;
    private String admissionNumber;
    private String hostelName;

    // Room allocation
    private String blockName;
    private String roomNumber;
    private String bedLabel;
    private LocalDate allocationStartDate;

    // Finance overview
    private long pendingInvoicesCount;
    private BigDecimal totalPendingDues;

    // Leaves overview
    private long totalLeavesApplied;
    private boolean hasActiveLeave;
    private String activeLeaveStatus;

    // Complaints overview
    private long openComplaintsCount;

    public StudentDashboardStats() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public void setAdmissionNumber(String admissionNumber) {
        this.admissionNumber = admissionNumber;
    }

    public String getHostelName() {
        return hostelName;
    }

    public void setHostelName(String hostelName) {
        this.hostelName = hostelName;
    }

    public String getBlockName() {
        return blockName;
    }

    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBedLabel() {
        return bedLabel;
    }

    public void setBedLabel(String bedLabel) {
        this.bedLabel = bedLabel;
    }

    public LocalDate getAllocationStartDate() {
        return allocationStartDate;
    }

    public void setAllocationStartDate(LocalDate allocationStartDate) {
        this.allocationStartDate = allocationStartDate;
    }

    public long getPendingInvoicesCount() {
        return pendingInvoicesCount;
    }

    public void setPendingInvoicesCount(long pendingInvoicesCount) {
        this.pendingInvoicesCount = pendingInvoicesCount;
    }

    public BigDecimal getTotalPendingDues() {
        return totalPendingDues;
    }

    public void setTotalPendingDues(BigDecimal totalPendingDues) {
        this.totalPendingDues = totalPendingDues;
    }

    public long getTotalLeavesApplied() {
        return totalLeavesApplied;
    }

    public void setTotalLeavesApplied(long totalLeavesApplied) {
        this.totalLeavesApplied = totalLeavesApplied;
    }

    public boolean isHasActiveLeave() {
        return hasActiveLeave;
    }

    public void setHasActiveLeave(boolean hasActiveLeave) {
        this.hasActiveLeave = hasActiveLeave;
    }

    public String getActiveLeaveStatus() {
        return activeLeaveStatus;
    }

    public void setActiveLeaveStatus(String activeLeaveStatus) {
        this.activeLeaveStatus = activeLeaveStatus;
    }

    public long getOpenComplaintsCount() {
        return openComplaintsCount;
    }

    public void setOpenComplaintsCount(long openComplaintsCount) {
        this.openComplaintsCount = openComplaintsCount;
    }
}
