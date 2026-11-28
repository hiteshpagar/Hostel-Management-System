package com.hms.modules.complaint.controller;

import com.hms.common.dto.ApiResponse;
import com.hms.common.enums.ComplaintPriority;
import com.hms.common.enums.ComplaintStatus;
import com.hms.common.exception.UnauthorizedException;
import com.hms.modules.complaint.dto.AssignComplaintRequest;
import com.hms.modules.complaint.dto.ComplaintResponse;
import com.hms.modules.complaint.dto.CreateComplaintRequest;
import com.hms.modules.complaint.dto.UpdateComplaintStatusRequest;
import com.hms.modules.complaint.service.ComplaintService;
import com.hms.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // ==========================================
    // STUDENT COMPLAINT ENDPOINTS
    // ==========================================

    @PostMapping("/complaints")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse response = complaintService.createComplaint(currentUser.getId(), request);
        return new ResponseEntity<>(ApiResponse.ok("Complaint registered successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/complaints/my-complaints")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getMyComplaints(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ComplaintResponse> list = complaintService.getMyComplaints(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    // ==========================================
    // STAFF ASSIGNED TICKETS
    // ==========================================

    @GetMapping("/complaints/assigned")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STAFF')")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getAssignedComplaints(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ComplaintResponse> list = complaintService.getAssignedComplaints(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    // ==========================================
    // HOSTEL MANAGEMENT ENDPOINTS
    // ==========================================

    @GetMapping("/hostels/{hostelId}/complaints")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STAFF')")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getHostelComplaints(
            @PathVariable Long hostelId,
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) ComplaintPriority priority,
            @RequestParam(required = false) String search,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        validateHostelAccess(currentUser, hostelId);

        List<ComplaintResponse> list = complaintService.getHostelComplaints(hostelId, status, category, priority, search);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/complaints/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STAFF', 'STUDENT')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaintById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse response = complaintService.getComplaintById(id);

        boolean isStudent = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        if (isStudent) {
            if (!response.getStudentUserId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You are not authorized to view another student's complaint");
            }
        } else {
            validateHostelAccess(currentUser, response.getHostelId());
        }

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PutMapping("/complaints/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> assignComplaint(
            @PathVariable Long id,
            @Valid @RequestBody AssignComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse complaint = complaintService.getComplaintById(id);
        validateHostelAccess(currentUser, complaint.getHostelId());

        ComplaintResponse response = complaintService.assignComplaint(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Complaint assigned successfully", response));
    }

    @PutMapping("/complaints/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STAFF')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComplaintStatusRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse complaint = complaintService.getComplaintById(id);
        validateHostelAccess(currentUser, complaint.getHostelId());

        ComplaintResponse response = complaintService.updateStatus(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Complaint status updated to " + request.getStatus(), response));
    }

    // ==========================================
    // TENANT ISOLATION GUARD
    // ==========================================

    private void validateHostelAccess(UserPrincipal currentUser, Long targetHostelId) {
        boolean isSuperAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (!isSuperAdmin) {
            if (currentUser.getHostelId() == null || !currentUser.getHostelId().equals(targetHostelId)) {
                throw new UnauthorizedException("Access denied: You are not authorized to access complaints for this hostel");
            }
        }
    }
}
