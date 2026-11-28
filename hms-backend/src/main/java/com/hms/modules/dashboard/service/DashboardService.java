package com.hms.modules.dashboard.service;

import com.hms.modules.dashboard.dto.HostelDashboardStats;
import com.hms.modules.dashboard.dto.StudentDashboardStats;
import com.hms.modules.dashboard.dto.SuperAdminDashboardStats;

public interface DashboardService {

    HostelDashboardStats getHostelDashboard(Long hostelId);

    SuperAdminDashboardStats getSuperAdminDashboard();

    StudentDashboardStats getStudentDashboard(Long studentUserId);
}
