package com.hms.repository;

import com.hms.common.enums.ComplaintPriority;
import com.hms.common.enums.ComplaintStatus;
import com.hms.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Complaint> findByHostelIdOrderByCreatedAtDesc(Long hostelId);

    List<Complaint> findByHostelIdAndStatusOrderByCreatedAtDesc(Long hostelId, ComplaintStatus status);

    List<Complaint> findByAssignedToIdOrderByCreatedAtDesc(Long staffUserId);

    List<Complaint> findByHostelIdAndCategoryOrderByCreatedAtDesc(Long hostelId, String category);

    List<Complaint> findByHostelIdAndPriorityOrderByCreatedAtDesc(Long hostelId, ComplaintPriority priority);
}
