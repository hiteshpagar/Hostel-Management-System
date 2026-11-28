package com.hms.repository;

import com.hms.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByReceiptNumber(String receiptNumber);

    List<Payment> findByInvoiceIdOrderByPaymentDateDesc(Long invoiceId);

    List<Payment> findByHostelIdOrderByPaymentDateDesc(Long hostelId);

    boolean existsByReceiptNumber(String receiptNumber);
}
