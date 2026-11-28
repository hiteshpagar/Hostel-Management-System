package com.hms.modules.complaint.service;

import com.hms.common.enums.ComplaintPriority;
import com.hms.common.enums.ComplaintStatus;
import com.hms.modules.complaint.dto.AssignComplaintRequest;
import com.hms.modules.complaint.dto.ComplaintResponse;
import com.hms.modules.complaint.dto.CreateComplaintRequest;
import com.hms.modules.complaint.dto.UpdateComplaintStatusRequest;

import java.util.List;

public interface ComplaintService {

    ComplaintResponse createComplaint(Long studentUserId, CreateComplaintRequest request);

    ComplaintResponse assignComplaint(Long complaintId, AssignComplaintRequest request, Long assignedByUserId);

    ComplaintResponse updateStatus(Long complaintId, UpdateComplaintStatusRequest request, Long updaterUserId);

    ComplaintResponse getComplaintById(Long complaintId);

    List<ComplaintResponse> getHostelComplaints(Long hostelId, ComplaintStatus status, String category, ComplaintPriority priority, String search);

    List<ComplaintResponse> getMyComplaints(Long studentUserId);

    List<ComplaintResponse> getAssignedComplaints(Long staffUserId);
}
