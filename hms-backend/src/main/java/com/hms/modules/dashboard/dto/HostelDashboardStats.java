package com.hms.modules.dashboard.dto;

import java.math.BigDecimal;

public class HostelDashboardStats {

    private Long hostelId;
    private String hostelName;

    // Occupancy & Capacity
    private long totalBlocks;
    private long totalRooms;
    private long totalBeds;
    private long occupiedBeds;
    private long availableBeds;
    private long maintenanceBeds;
    private double occupancyRatePercentage;

    // Student Count
    private long totalStudents;

    // Operations & Safety
    private long pendingLeavesCount;
    private long approvedActiveLeavesCount;
    private long openComplaintsCount;
    private long inProgressComplaintsCount;

    // Finance Overview
    private BigDecimal totalInvoicedAmount;
    private BigDecimal totalPaidAmount;
    private BigDecimal totalPendingDueAmount;

    public HostelDashboardStats() {
    }

    public Long getHostelId() {
        return hostelId;
    }

    public void setHostelId(Long hostelId) {
        this.hostelId = hostelId;
    }

    public String getHostelName() {
        return hostelName;
    }

    public void setHostelName(String hostelName) {
        this.hostelName = hostelName;
    }

    public long getTotalBlocks() {
        return totalBlocks;
    }

    public void setTotalBlocks(long totalBlocks) {
        this.totalBlocks = totalBlocks;
    }

    public long getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(long totalRooms) {
        this.totalRooms = totalRooms;
    }

    public long getTotalBeds() {
        return totalBeds;
    }

    public void setTotalBeds(long totalBeds) {
        this.totalBeds = totalBeds;
    }

    public long getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(long occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public long getAvailableBeds() {
        return availableBeds;
    }

    public void setAvailableBeds(long availableBeds) {
        this.availableBeds = availableBeds;
    }

    public long getMaintenanceBeds() {
        return maintenanceBeds;
    }

    public void setMaintenanceBeds(long maintenanceBeds) {
        this.maintenanceBeds = maintenanceBeds;
    }

    public double getOccupancyRatePercentage() {
        return occupancyRatePercentage;
    }

    public void setOccupancyRatePercentage(double occupancyRatePercentage) {
        this.occupancyRatePercentage = occupancyRatePercentage;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getPendingLeavesCount() {
        return pendingLeavesCount;
    }

    public void setPendingLeavesCount(long pendingLeavesCount) {
        this.pendingLeavesCount = pendingLeavesCount;
    }

    public long getApprovedActiveLeavesCount() {
        return approvedActiveLeavesCount;
    }

    public void setApprovedActiveLeavesCount(long approvedActiveLeavesCount) {
        this.approvedActiveLeavesCount = approvedActiveLeavesCount;
    }

    public long getOpenComplaintsCount() {
        return openComplaintsCount;
    }

    public void setOpenComplaintsCount(long openComplaintsCount) {
        this.openComplaintsCount = openComplaintsCount;
    }

    public long getInProgressComplaintsCount() {
        return inProgressComplaintsCount;
    }

    public void setInProgressComplaintsCount(long inProgressComplaintsCount) {
        this.inProgressComplaintsCount = inProgressComplaintsCount;
    }

    public BigDecimal getTotalInvoicedAmount() {
        return totalInvoicedAmount;
    }

    public void setTotalInvoicedAmount(BigDecimal totalInvoicedAmount) {
        this.totalInvoicedAmount = totalInvoicedAmount;
    }

    public BigDecimal getTotalPaidAmount() {
        return totalPaidAmount;
    }

    public void setTotalPaidAmount(BigDecimal totalPaidAmount) {
        this.totalPaidAmount = totalPaidAmount;
    }

    public BigDecimal getTotalPendingDueAmount() {
        return totalPendingDueAmount;
    }

    public void setTotalPendingDueAmount(BigDecimal totalPendingDueAmount) {
        this.totalPendingDueAmount = totalPendingDueAmount;
    }
}
