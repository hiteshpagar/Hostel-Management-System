package com.hms.modules.dashboard.controller;

import com.hms.common.dto.ApiResponse;
import com.hms.common.exception.UnauthorizedException;
import com.hms.modules.dashboard.dto.HostelDashboardStats;
import com.hms.modules.dashboard.dto.StudentDashboardStats;
import com.hms.modules.dashboard.dto.SuperAdminDashboardStats;
import com.hms.modules.dashboard.service.DashboardService;
import com.hms.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/hostels/{hostelId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<HostelDashboardStats>> getHostelDashboard(
            @PathVariable Long hostelId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        validateHostelAccess(currentUser, hostelId);

        HostelDashboardStats stats = dashboardService.getHostelDashboard(hostelId);
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/super-admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SuperAdminDashboardStats>> getSuperAdminDashboard() {
        SuperAdminDashboardStats stats = dashboardService.getSuperAdminDashboard();
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<StudentDashboardStats>> getStudentDashboard(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        StudentDashboardStats stats = dashboardService.getStudentDashboard(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    // ==========================================
    // TENANT ISOLATION GUARD
    // ==========================================

    private void validateHostelAccess(UserPrincipal currentUser, Long targetHostelId) {
        boolean isSuperAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (!isSuperAdmin) {
            if (currentUser.getHostelId() == null || !currentUser.getHostelId().equals(targetHostelId)) {
                throw new UnauthorizedException("Access denied: You are not authorized to view analytics for this hostel");
            }
        }
    }
}
