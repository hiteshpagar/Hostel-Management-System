package com.hms.modules.dashboard.service;

import com.hms.common.enums.*;
import com.hms.common.exception.ResourceNotFoundException;
import com.hms.entity.*;
import com.hms.modules.dashboard.dto.HostelDashboardStats;
import com.hms.modules.dashboard.dto.StudentDashboardStats;
import com.hms.modules.dashboard.dto.SuperAdminDashboardStats;
import com.hms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final HostelRepository hostelRepository;
    private final HostelBlockRepository blockRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RoomAllocationRepository roomAllocationRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final ComplaintRepository complaintRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    public DashboardServiceImpl(HostelRepository hostelRepository,
                                HostelBlockRepository blockRepository,
                                RoomRepository roomRepository,
                                BedRepository bedRepository,
                                StudentProfileRepository studentProfileRepository,
                                RoomAllocationRepository roomAllocationRepository,
                                LeaveRequestRepository leaveRequestRepository,
                                ComplaintRepository complaintRepository,
                                InvoiceRepository invoiceRepository,
                                PaymentRepository paymentRepository) {
        this.hostelRepository = hostelRepository;
        this.blockRepository = blockRepository;
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.roomAllocationRepository = roomAllocationRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.complaintRepository = complaintRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public HostelDashboardStats getHostelDashboard(Long hostelId) {
        Hostel hostel = hostelRepository.findById(hostelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel", "id", hostelId));

        HostelDashboardStats stats = new HostelDashboardStats();
        stats.setHostelId(hostel.getId());
        stats.setHostelName(hostel.getName());

        // Inventory counts
        long totalBlocks = blockRepository.findByHostelId(hostelId).size();
        long totalRooms = roomRepository.findByHostelId(hostelId).size();
        List<Bed> beds = bedRepository.findByHostelId(hostelId);
        long totalBeds = beds.size();
        long occupiedBeds = beds.stream().filter(b -> b.getStatus() == BedStatus.OCCUPIED).count();
        long availableBeds = beds.stream().filter(b -> b.getStatus() == BedStatus.AVAILABLE).count();
        long maintenanceBeds = beds.stream().filter(b -> b.getStatus() == BedStatus.MAINTENANCE).count();

        double occupancyRate = totalBeds > 0
                ? BigDecimal.valueOf((double) occupiedBeds / totalBeds * 100).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;

        stats.setTotalBlocks(totalBlocks);
        stats.setTotalRooms(totalRooms);
        stats.setTotalBeds(totalBeds);
        stats.setOccupiedBeds(occupiedBeds);
        stats.setAvailableBeds(availableBeds);
        stats.setMaintenanceBeds(maintenanceBeds);
        stats.setOccupancyRatePercentage(occupancyRate);

        // Student counts
        long totalStudents = studentProfileRepository.findByHostelId(hostelId).size();
        stats.setTotalStudents(totalStudents);

        // Leave & Security stats
        List<LeaveRequest> leaves = leaveRequestRepository.findByHostelIdOrderByCreatedAtDesc(hostelId);
        long pendingLeaves = leaves.stream().filter(l -> l.getStatus() == LeaveStatus.PENDING).count();
        long approvedLeaves = leaves.stream().filter(l -> l.getStatus() == LeaveStatus.APPROVED).count();
        stats.setPendingLeavesCount(pendingLeaves);
        stats.setApprovedActiveLeavesCount(approvedLeaves);

        // Complaints stats
        List<Complaint> complaints = complaintRepository.findByHostelIdOrderByCreatedAtDesc(hostelId);
        long openComplaints = complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.OPEN || c.getStatus() == ComplaintStatus.ASSIGNED).count();
        long inProgressComplaints = complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.IN_PROGRESS).count();
        stats.setOpenComplaintsCount(openComplaints);
        stats.setInProgressComplaintsCount(inProgressComplaints);

        // Financial Overview
        List<Invoice> invoices = invoiceRepository.findByHostelIdOrderByCreatedAtDesc(hostelId);
        BigDecimal totalInvoiced = invoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.CANCELLED)
                .map(Invoice::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = invoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.CANCELLED)
                .map(Invoice::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPending = totalInvoiced.subtract(totalPaid);

        stats.setTotalInvoicedAmount(totalInvoiced);
        stats.setTotalPaidAmount(totalPaid);
        stats.setTotalPendingDueAmount(totalPending);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public SuperAdminDashboardStats getSuperAdminDashboard() {
        SuperAdminDashboardStats stats = new SuperAdminDashboardStats();

        List<Hostel> allHostels = hostelRepository.findAll();
        stats.setTotalHostels(allHostels.size());
        stats.setActiveHostels(allHostels.stream().filter(h -> "ACTIVE".equalsIgnoreCase(h.getStatus())).count());

        List<Bed> allBeds = bedRepository.findAll();
        long totalBeds = allBeds.size();
        long occupiedBeds = allBeds.stream().filter(b -> b.getStatus() == BedStatus.OCCUPIED).count();
        double occupancyRate = totalBeds > 0
                ? BigDecimal.valueOf((double) occupiedBeds / totalBeds * 100).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;

        stats.setTotalBedsPlatform(totalBeds);
        stats.setTotalOccupiedBedsPlatform(occupiedBeds);
        stats.setPlatformOccupancyRate(occupancyRate);
        stats.setTotalStudentsPlatform(studentProfileRepository.count());

        List<Invoice> allInvoices = invoiceRepository.findAll();
        BigDecimal totalInvoiced = allInvoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.CANCELLED)
                .map(Invoice::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRevenue = allInvoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.CANCELLED)
                .map(Invoice::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setTotalInvoicedPlatform(totalInvoiced);
        stats.setTotalRevenueCollectedPlatform(totalRevenue);
        stats.setTotalPendingDuePlatform(totalInvoiced.subtract(totalRevenue));

        List<Complaint> allComplaints = complaintRepository.findAll();
        long openComplaints = allComplaints.stream()
                .filter(c -> c.getStatus() == ComplaintStatus.OPEN || c.getStatus() == ComplaintStatus.ASSIGNED || c.getStatus() == ComplaintStatus.IN_PROGRESS)
                .count();
        stats.setTotalOpenComplaintsPlatform(openComplaints);

        List<LeaveRequest> allLeaves = leaveRequestRepository.findAll();
        long activeLeaves = allLeaves.stream().filter(l -> l.getStatus() == LeaveStatus.APPROVED).count();
        stats.setTotalActiveLeavesPlatform(activeLeaves);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardStats getStudentDashboard(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + studentUserId));

        StudentDashboardStats stats = new StudentDashboardStats();
        stats.setStudentId(student.getId());
        stats.setFullName(student.getUser().getFirstName() + " " + student.getUser().getLastName());
        stats.setAdmissionNumber(student.getAdmissionNumber());
        stats.setHostelName(student.getHostel().getName());

        // Active bed/room allocation
        Optional<RoomAllocation> activeAlloc = roomAllocationRepository.findByStudentIdAndStatus(student.getId(), AllocationStatus.ACTIVE);
        activeAlloc.ifPresent(alloc -> {
            Bed bed = alloc.getBed();
            stats.setBedLabel(bed.getBedLabel());
            stats.setAllocationStartDate(alloc.getStartDate());
            if (bed.getRoom() != null) {
                stats.setRoomNumber(bed.getRoom().getRoomNumber());
                if (bed.getRoom().getBlock() != null) {
                    stats.setBlockName(bed.getRoom().getBlock().getName());
                }
            }
        });

        // Invoices and dues
        List<Invoice> invoices = invoiceRepository.findByStudentIdOrderByCreatedAtDesc(student.getId());
        long pendingCount = invoices.stream()
                .filter(i -> i.getStatus() == InvoiceStatus.PENDING || i.getStatus() == InvoiceStatus.PARTIALLY_PAID || i.getStatus() == InvoiceStatus.OVERDUE)
                .count();

        BigDecimal totalDue = invoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.CANCELLED && i.getStatus() != InvoiceStatus.PAID)
                .map(i -> i.getAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setPendingInvoicesCount(pendingCount);
        stats.setTotalPendingDues(totalDue);

        // Leaves overview
        List<LeaveRequest> leaves = leaveRequestRepository.findByStudentIdOrderByCreatedAtDesc(student.getId());
        stats.setTotalLeavesApplied(leaves.size());
        Optional<LeaveRequest> activeLeave = leaves.stream()
                .filter(l -> l.getStatus() == LeaveStatus.APPROVED || l.getStatus() == LeaveStatus.PENDING)
                .findFirst();

        if (activeLeave.isPresent()) {
            stats.setHasActiveLeave(true);
            stats.setActiveLeaveStatus(activeLeave.get().getStatus().name());
        } else {
            stats.setHasActiveLeave(false);
            stats.setActiveLeaveStatus("NONE");
        }

        // Complaints count
        List<Complaint> complaints = complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId());
        long openComplaints = complaints.stream()
                .filter(c -> c.getStatus() != ComplaintStatus.CLOSED && c.getStatus() != ComplaintStatus.RESOLVED)
                .count();
        stats.setOpenComplaintsCount(openComplaints);

        return stats;
    }
}
