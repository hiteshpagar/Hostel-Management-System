package com.hms.repository;

import com.hms.common.enums.InvoiceStatus;
import com.hms.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByHostelIdAndInvoiceNumber(Long hostelId, String invoiceNumber);

    List<Invoice> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Invoice> findByHostelIdOrderByCreatedAtDesc(Long hostelId);

    List<Invoice> findByHostelIdAndStatusOrderByCreatedAtDesc(Long hostelId, InvoiceStatus status);

    boolean existsByHostelIdAndInvoiceNumber(Long hostelId, String invoiceNumber);
}
