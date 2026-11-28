package com.hms.modules.complaint.service;

import com.hms.common.enums.AllocationStatus;
import com.hms.common.enums.ComplaintPriority;
import com.hms.common.enums.ComplaintStatus;
import com.hms.common.enums.RoleType;
import com.hms.common.exception.BadRequestException;
import com.hms.common.exception.ResourceNotFoundException;
import com.hms.entity.*;
import com.hms.modules.complaint.dto.AssignComplaintRequest;
import com.hms.modules.complaint.dto.ComplaintResponse;
import com.hms.modules.complaint.dto.CreateComplaintRequest;
import com.hms.modules.complaint.dto.UpdateComplaintStatusRequest;
import com.hms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final HostelRepository hostelRepository;
    private final RoomRepository roomRepository;
    private final RoomAllocationRepository roomAllocationRepository;

    public ComplaintServiceImpl(ComplaintRepository complaintRepository,
                                StudentProfileRepository studentProfileRepository,
                                UserRepository userRepository,
                                HostelRepository hostelRepository,
                                RoomRepository roomRepository,
                                RoomAllocationRepository roomAllocationRepository) {
        this.complaintRepository = complaintRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.hostelRepository = hostelRepository;
        this.roomRepository = roomRepository;
        this.roomAllocationRepository = roomAllocationRepository;
    }

    @Override
    @Transactional
    public ComplaintResponse createComplaint(Long studentUserId, CreateComplaintRequest request) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + studentUserId));

        Room room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));
            if (!room.getHostel().getId().equals(student.getHostel().getId())) {
                throw new BadRequestException("Specified room does not belong to your hostel");
            }
        } else {
            // Automatically associate with the student's active room allocation if available
            Optional<RoomAllocation> activeAlloc = roomAllocationRepository.findByStudentIdAndStatus(student.getId(), AllocationStatus.ACTIVE);
            if (activeAlloc.isPresent() && activeAlloc.get().getBed() != null) {
                room = activeAlloc.get().getBed().getRoom();
            }
        }

        Complaint complaint = new Complaint();
        complaint.setHostel(student.getHostel());
        complaint.setStudent(student);
        complaint.setRoom(room);
        complaint.setCategory(request.getCategory().trim().toUpperCase());
        complaint.setTitle(request.getTitle().trim());
        complaint.setDescription(request.getDescription().trim());
        complaint.setPriority(request.getPriority() != null ? request.getPriority() : ComplaintPriority.MEDIUM);
        complaint.setStatus(ComplaintStatus.OPEN);

        Complaint saved = complaintRepository.save(complaint);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public ComplaintResponse assignComplaint(Long complaintId, AssignComplaintRequest request, Long assignedByUserId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        User staff = userRepository.findById(request.getStaffUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getStaffUserId()));

        if (staff.getRole() != RoleType.ROLE_STAFF && staff.getRole() != RoleType.ROLE_WARDEN && staff.getRole() != RoleType.ROLE_HOSTEL_ADMIN) {
            throw new BadRequestException("Complaints can only be assigned to Staff, Warden, or Hostel Admin members");
        }

        if (staff.getHostel() != null && !staff.getHostel().getId().equals(complaint.getHostel().getId())) {
            throw new BadRequestException("Staff member does not belong to the complaint's hostel");
        }

        complaint.setAssignedTo(staff);
        complaint.setStatus(ComplaintStatus.ASSIGNED);

        if (StringUtils.hasText(request.getNotes())) {
            String existingNotes = complaint.getResolutionNotes();
            String assignNote = "[Assigned to " + staff.getFirstName() + " " + staff.getLastName() + "]: " + request.getNotes().trim();
            complaint.setResolutionNotes(StringUtils.hasText(existingNotes) ? existingNotes + " | " + assignNote : assignNote);
        }

        Complaint updated = complaintRepository.save(complaint);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public ComplaintResponse updateStatus(Long complaintId, UpdateComplaintStatusRequest request, Long updaterUserId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        ComplaintStatus newStatus = request.getStatus();

        if (newStatus == ComplaintStatus.RESOLVED || newStatus == ComplaintStatus.CLOSED) {
            if (!StringUtils.hasText(request.getResolutionNotes())) {
                throw new BadRequestException("Resolution notes are required when resolving or closing a complaint");
            }
            if (complaint.getResolvedAt() == null) {
                complaint.setResolvedAt(LocalDateTime.now());
            }
        }

        complaint.setStatus(newStatus);
        if (StringUtils.hasText(request.getResolutionNotes())) {
            complaint.setResolutionNotes(request.getResolutionNotes().trim());
        }

        Complaint updated = complaintRepository.save(complaint);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));
        return mapToResponse(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getHostelComplaints(Long hostelId, ComplaintStatus status, String category, ComplaintPriority priority, String search) {
        if (!hostelRepository.existsById(hostelId)) {
            throw new ResourceNotFoundException("Hostel", "id", hostelId);
        }

        List<Complaint> list = complaintRepository.findByHostelIdOrderByCreatedAtDesc(hostelId);

        return list.stream()
                .filter(c -> status == null || c.getStatus() == status)
                .filter(c -> !StringUtils.hasText(category) || c.getCategory().equalsIgnoreCase(category.trim()))
                .filter(c -> priority == null || c.getPriority() == priority)
                .filter(c -> {
                    if (!StringUtils.hasText(search)) return true;
                    String q = search.trim().toLowerCase();
                    String studentName = (c.getStudent().getUser().getFirstName() + " " + c.getStudent().getUser().getLastName()).toLowerCase();
                    return c.getTitle().toLowerCase().contains(q)
                            || c.getDescription().toLowerCase().contains(q)
                            || studentName.contains(q)
                            || c.getStudent().getAdmissionNumber().toLowerCase().contains(q)
                            || (c.getRoom() != null && c.getRoom().getRoomNumber().toLowerCase().contains(q));
                })
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + studentUserId));

        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAssignedComplaints(Long staffUserId) {
        return complaintRepository.findByAssignedToIdOrderByCreatedAtDesc(staffUserId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // MAPPER
    // ==========================================

    private ComplaintResponse mapToResponse(Complaint c) {
        ComplaintResponse response = new ComplaintResponse();
        response.setId(c.getId());
        response.setHostelId(c.getHostel().getId());
        response.setHostelName(c.getHostel().getName());

        StudentProfile sp = c.getStudent();
        User studentUser = sp.getUser();
        response.setStudentId(sp.getId());
        response.setStudentUserId(studentUser.getId());
        response.setStudentName(studentUser.getFirstName() + " " + studentUser.getLastName());
        response.setAdmissionNumber(sp.getAdmissionNumber());
        response.setStudentPhone(studentUser.getPhoneNumber());
        response.setStudentEmail(studentUser.getEmail());

        if (c.getRoom() != null) {
            response.setRoomId(c.getRoom().getId());
            response.setRoomNumber(c.getRoom().getRoomNumber());
            if (c.getRoom().getBlock() != null) {
                response.setBlockName(c.getRoom().getBlock().getName());
            }
        }

        response.setCategory(c.getCategory());
        response.setTitle(c.getTitle());
        response.setDescription(c.getDescription());
        response.setPriority(c.getPriority());
        response.setStatus(c.getStatus());

        if (c.getAssignedTo() != null) {
            User staff = c.getAssignedTo();
            response.setAssignedToUserId(staff.getId());
            response.setAssignedToName(staff.getFirstName() + " " + staff.getLastName());
            response.setAssignedToEmail(staff.getEmail());
            response.setAssignedToPhone(staff.getPhoneNumber());
        }

        response.setResolutionNotes(c.getResolutionNotes());
        response.setResolvedAt(c.getResolvedAt());
        response.setCreatedAt(c.getCreatedAt());
        response.setUpdatedAt(c.getUpdatedAt());

        return response;
    }
}
