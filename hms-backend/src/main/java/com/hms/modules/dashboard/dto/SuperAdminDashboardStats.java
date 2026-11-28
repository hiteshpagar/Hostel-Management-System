package com.hms.modules.dashboard.dto;

import java.math.BigDecimal;

public class SuperAdminDashboardStats {

    private long totalHostels;
    private long activeHostels;

    private long totalStudentsPlatform;
    private long totalBedsPlatform;
    private long totalOccupiedBedsPlatform;
    private double platformOccupancyRate;

    private BigDecimal totalInvoicedPlatform;
    private BigDecimal totalRevenueCollectedPlatform;
    private BigDecimal totalPendingDuePlatform;

    private long totalOpenComplaintsPlatform;
    private long totalActiveLeavesPlatform;

    public SuperAdminDashboardStats() {
    }

    public long getTotalHostels() {
        return totalHostels;
    }

    public void setTotalHostels(long totalHostels) {
        this.totalHostels = totalHostels;
    }

    public long getActiveHostels() {
        return activeHostels;
    }

    public void setActiveHostels(long activeHostels) {
        this.activeHostels = activeHostels;
    }

    public long getTotalStudentsPlatform() {
        return totalStudentsPlatform;
    }

    public void setTotalStudentsPlatform(long totalStudentsPlatform) {
        this.totalStudentsPlatform = totalStudentsPlatform;
    }

    public long getTotalBedsPlatform() {
        return totalBedsPlatform;
    }

    public void setTotalBedsPlatform(long totalBedsPlatform) {
        this.totalBedsPlatform = totalBedsPlatform;
    }

    public long getTotalOccupiedBedsPlatform() {
        return totalOccupiedBedsPlatform;
    }

    public void setTotalOccupiedBedsPlatform(long totalOccupiedBedsPlatform) {
        this.totalOccupiedBedsPlatform = totalOccupiedBedsPlatform;
    }

    public double getPlatformOccupancyRate() {
        return platformOccupancyRate;
    }

    public void setPlatformOccupancyRate(double platformOccupancyRate) {
        this.platformOccupancyRate = platformOccupancyRate;
    }

    public BigDecimal getTotalInvoicedPlatform() {
        return totalInvoicedPlatform;
    }

    public void setTotalInvoicedPlatform(BigDecimal totalInvoicedPlatform) {
        this.totalInvoicedPlatform = totalInvoicedPlatform;
    }

    public BigDecimal getTotalRevenueCollectedPlatform() {
        return totalRevenueCollectedPlatform;
    }

    public void setTotalRevenueCollectedPlatform(BigDecimal totalRevenueCollectedPlatform) {
        this.totalRevenueCollectedPlatform = totalRevenueCollectedPlatform;
    }

    public BigDecimal getTotalPendingDuePlatform() {
        return totalPendingDuePlatform;
    }

    public void setTotalPendingDuePlatform(BigDecimal totalPendingDuePlatform) {
        this.totalPendingDuePlatform = totalPendingDuePlatform;
    }

    public long getTotalOpenComplaintsPlatform() {
        return totalOpenComplaintsPlatform;
    }

    public void setTotalOpenComplaintsPlatform(long totalOpenComplaintsPlatform) {
        this.totalOpenComplaintsPlatform = totalOpenComplaintsPlatform;
    }

    public long getTotalActiveLeavesPlatform() {
        return totalActiveLeavesPlatform;
    }

    public void setTotalActiveLeavesPlatform(long totalActiveLeavesPlatform) {
        this.totalActiveLeavesPlatform = totalActiveLeavesPlatform;
    }
}
