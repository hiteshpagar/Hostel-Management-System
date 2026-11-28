package com.hms.modules.finance.service;

import com.hms.common.enums.AllocationStatus;
import com.hms.common.enums.InvoiceStatus;
import com.hms.common.exception.BadRequestException;
import com.hms.common.exception.ResourceNotFoundException;
import com.hms.entity.*;
import com.hms.modules.finance.dto.CreateInvoiceRequest;
import com.hms.modules.finance.dto.InvoiceResponse;
import com.hms.modules.finance.dto.PaymentResponse;
import com.hms.modules.finance.dto.RecordPaymentRequest;
import com.hms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class FinanceServiceImpl implements FinanceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final HostelRepository hostelRepository;
    private final UserRepository userRepository;
    private final RoomAllocationRepository roomAllocationRepository;

    public FinanceServiceImpl(InvoiceRepository invoiceRepository,
                              PaymentRepository paymentRepository,
                              StudentProfileRepository studentProfileRepository,
                              HostelRepository hostelRepository,
                              UserRepository userRepository,
                              RoomAllocationRepository roomAllocationRepository) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.hostelRepository = hostelRepository;
        this.userRepository = userRepository;
        this.roomAllocationRepository = roomAllocationRepository;
    }

    @Override
    @Transactional
    public InvoiceResponse createInvoice(Long hostelId, CreateInvoiceRequest request) {
        Hostel hostel = hostelRepository.findById(hostelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel", "id", hostelId));

        StudentProfile student = studentProfileRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("StudentProfile", "id", request.getStudentId()));

        if (!student.getHostel().getId().equals(hostelId)) {
            throw new BadRequestException("Student does not belong to the specified hostel");
        }

        String invoiceNumber = StringUtils.hasText(request.getInvoiceNumber())
                ? request.getInvoiceNumber().trim().toUpperCase()
                : generateInvoiceNumber(hostel.getCode());

        if (invoiceRepository.existsByHostelIdAndInvoiceNumber(hostelId, invoiceNumber)) {
            throw new BadRequestException("An invoice with number '" + invoiceNumber + "' already exists for this hostel");
        }

        Invoice invoice = new Invoice();
        invoice.setHostel(hostel);
        invoice.setStudent(student);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setTitle(request.getTitle().trim());
        invoice.setAmount(request.getAmount());
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setDueDate(request.getDueDate());
        invoice.setStatus(InvoiceStatus.PENDING);

        Invoice saved = invoiceRepository.save(invoice);
        return mapToInvoiceResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse recordPayment(Long invoiceId, RecordPaymentRequest request, Long recordedByUserId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "id", invoiceId));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BadRequestException("This invoice is already fully paid");
        }

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new BadRequestException("Cannot record payment for a cancelled invoice");
        }

        BigDecimal balanceAmount = invoice.getAmount().subtract(invoice.getPaidAmount());
        if (request.getAmount().compareTo(balanceAmount) > 0) {
            throw new BadRequestException("Payment amount (" + request.getAmount() + ") exceeds remaining balance (" + balanceAmount + ")");
        }

        // 1. Update Invoice Paid Amount and Status
        BigDecimal newPaidAmount = invoice.getPaidAmount().add(request.getAmount());
        invoice.setPaidAmount(newPaidAmount);

        if (newPaidAmount.compareTo(invoice.getAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        invoiceRepository.save(invoice);

        // 2. Generate Payment Receipt
        User recordedBy = recordedByUserId != null
                ? userRepository.findById(recordedByUserId).orElse(null)
                : null;

        String receiptNumber = generateReceiptNumber(invoice.getHostel().getCode());

        Payment payment = new Payment();
        payment.setHostel(invoice.getHostel());
        payment.setInvoice(invoice);
        payment.setReceiptNumber(receiptNumber);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionReference(request.getTransactionReference());
        payment.setRecordedBy(recordedBy);
        payment.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDateTime.now());
        payment.setNotes(request.getNotes());

        Payment saved = paymentRepository.save(payment);
        return mapToPaymentResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "id", invoiceId));
        return mapToInvoiceResponse(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getHostelInvoices(Long hostelId, InvoiceStatus status, String search) {
        if (!hostelRepository.existsById(hostelId)) {
            throw new ResourceNotFoundException("Hostel", "id", hostelId);
        }

        List<Invoice> list = status != null
                ? invoiceRepository.findByHostelIdAndStatusOrderByCreatedAtDesc(hostelId, status)
                : invoiceRepository.findByHostelIdOrderByCreatedAtDesc(hostelId);

        return list.stream()
                .filter(inv -> {
                    if (!StringUtils.hasText(search)) return true;
                    String q = search.trim().toLowerCase();
                    String studentName = (inv.getStudent().getUser().getFirstName() + " " + inv.getStudent().getUser().getLastName()).toLowerCase();
                    return inv.getInvoiceNumber().toLowerCase().contains(q)
                            || inv.getTitle().toLowerCase().contains(q)
                            || studentName.contains(q)
                            || inv.getStudent().getAdmissionNumber().toLowerCase().contains(q);
                })
                .map(this::mapToInvoiceResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getMyInvoices(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + studentUserId));

        return invoiceRepository.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(this::mapToInvoiceResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getHostelPayments(Long hostelId) {
        if (!hostelRepository.existsById(hostelId)) {
            throw new ResourceNotFoundException("Hostel", "id", hostelId);
        }
        return paymentRepository.findByHostelIdOrderByPaymentDateDesc(hostelId).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getInvoicePayments(Long invoiceId) {
        return paymentRepository.findByInvoiceIdOrderByPaymentDateDesc(invoiceId).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReceiptNumber(String receiptNumber) {
        Payment payment = paymentRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for receipt: " + receiptNumber));
        return mapToPaymentResponse(payment);
    }

    // ==========================================
    // GENERATORS & MAPPERS
    // ==========================================

    private String generateInvoiceNumber(String hostelCode) {
        String prefix = (StringUtils.hasText(hostelCode) ? hostelCode.toUpperCase() : "HMS") + "-" + Year.now().getValue();
        int randomSeq = ThreadLocalRandom.current().nextInt(10000, 99999);
        return "INV-" + prefix + "-" + randomSeq;
    }

    private String generateReceiptNumber(String hostelCode) {
        String prefix = (StringUtils.hasText(hostelCode) ? hostelCode.toUpperCase() : "HMS") + "-" + Year.now().getValue();
        int randomSeq = ThreadLocalRandom.current().nextInt(10000, 99999);
        return "RCP-" + prefix + "-" + randomSeq;
    }

    private InvoiceResponse mapToInvoiceResponse(Invoice inv) {
        InvoiceResponse response = new InvoiceResponse();
        response.setId(inv.getId());
        response.setHostelId(inv.getHostel().getId());
        response.setHostelName(inv.getHostel().getName());

        StudentProfile sp = inv.getStudent();
        User u = sp.getUser();
        response.setStudentId(sp.getId());
        response.setStudentUserId(u.getId());
        response.setStudentName(u.getFirstName() + " " + u.getLastName());
        response.setAdmissionNumber(sp.getAdmissionNumber());
        response.setStudentPhone(u.getPhoneNumber());
        response.setStudentEmail(u.getEmail());

        // Bed/Room details
        Optional<RoomAllocation> activeAlloc = roomAllocationRepository.findByStudentIdAndStatus(sp.getId(), AllocationStatus.ACTIVE);
        activeAlloc.ifPresent(alloc -> {
            Bed bed = alloc.getBed();
            if (bed.getRoom() != null) {
                response.setRoomNumber(bed.getRoom().getRoomNumber());
                if (bed.getRoom().getBlock() != null) {
                    response.setBlockName(bed.getRoom().getBlock().getName());
                }
            }
        });

        response.setInvoiceNumber(inv.getInvoiceNumber());
        response.setTitle(inv.getTitle());
        response.setAmount(inv.getAmount());
        response.setPaidAmount(inv.getPaidAmount());
        response.setBalanceAmount(inv.getAmount().subtract(inv.getPaidAmount()));
        response.setDueDate(inv.getDueDate());
        response.setStatus(inv.getStatus());

        List<PaymentResponse> payments = paymentRepository.findByInvoiceIdOrderByPaymentDateDesc(inv.getId()).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
        response.setPayments(payments);

        response.setCreatedAt(inv.getCreatedAt());
        response.setUpdatedAt(inv.getUpdatedAt());

        return response;
    }

    private PaymentResponse mapToPaymentResponse(Payment p) {
        PaymentResponse response = new PaymentResponse();
        response.setId(p.getId());
        response.setHostelId(p.getHostel().getId());
        response.setHostelName(p.getHostel().getName());

        response.setInvoiceId(p.getInvoice().getId());
        response.setInvoiceNumber(p.getInvoice().getInvoiceNumber());
        response.setInvoiceTitle(p.getInvoice().getTitle());

        StudentProfile sp = p.getInvoice().getStudent();
        response.setStudentId(sp.getId());
        response.setStudentName(sp.getUser().getFirstName() + " " + sp.getUser().getLastName());
        response.setAdmissionNumber(sp.getAdmissionNumber());

        response.setReceiptNumber(p.getReceiptNumber());
        response.setAmount(p.getAmount());
        response.setPaymentMethod(p.getPaymentMethod());
        response.setTransactionReference(p.getTransactionReference());

        if (p.getRecordedBy() != null) {
            response.setRecordedByUserId(p.getRecordedBy().getId());
            response.setRecordedByName(p.getRecordedBy().getFirstName() + " " + p.getRecordedBy().getLastName());
        }

        response.setPaymentDate(p.getPaymentDate());
        response.setNotes(p.getNotes());
        response.setCreatedAt(p.getCreatedAt());

        return response;
    }
}
