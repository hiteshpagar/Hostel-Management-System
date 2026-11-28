package com.hms.modules.finance.controller;

import com.hms.common.dto.ApiResponse;
import com.hms.common.enums.InvoiceStatus;
import com.hms.common.exception.UnauthorizedException;
import com.hms.modules.finance.dto.CreateInvoiceRequest;
import com.hms.modules.finance.dto.InvoiceResponse;
import com.hms.modules.finance.dto.PaymentResponse;
import com.hms.modules.finance.dto.RecordPaymentRequest;
import com.hms.modules.finance.service.FinanceService;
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
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    // ==========================================
    // INVOICE ENDPOINTS
    // ==========================================

    @PostMapping("/hostels/{hostelId}/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> createInvoice(
            @PathVariable Long hostelId,
            @Valid @RequestBody CreateInvoiceRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        validateHostelAccess(currentUser, hostelId);

        InvoiceResponse response = financeService.createInvoice(hostelId, request);
        return new ResponseEntity<>(ApiResponse.ok("Invoice created successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/hostels/{hostelId}/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getHostelInvoices(
            @PathVariable Long hostelId,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) String search,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        validateHostelAccess(currentUser, hostelId);

        List<InvoiceResponse> list = financeService.getHostelInvoices(hostelId, status, search);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/invoices/my-invoices")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getMyInvoices(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<InvoiceResponse> list = financeService.getMyInvoices(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/invoices/{invoiceId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STUDENT')")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoiceById(
            @PathVariable Long invoiceId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        InvoiceResponse invoice = financeService.getInvoiceById(invoiceId);

        boolean isStudent = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        if (isStudent) {
            if (!invoice.getStudentUserId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You are not authorized to view another student's invoice");
            }
        } else {
            validateHostelAccess(currentUser, invoice.getHostelId());
        }

        return ResponseEntity.ok(ApiResponse.ok(invoice));
    }

    // ==========================================
    // PAYMENT & RECEIPT ENDPOINTS
    // ==========================================

    @PostMapping("/invoices/{invoiceId}/payments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(
            @PathVariable Long invoiceId,
            @Valid @RequestBody RecordPaymentRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        InvoiceResponse invoice = financeService.getInvoiceById(invoiceId);
        validateHostelAccess(currentUser, invoice.getHostelId());

        PaymentResponse response = financeService.recordPayment(invoiceId, request, currentUser.getId());
        return new ResponseEntity<>(ApiResponse.ok("Payment recorded successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/invoices/{invoiceId}/payments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STUDENT')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getInvoicePayments(
            @PathVariable Long invoiceId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        InvoiceResponse invoice = financeService.getInvoiceById(invoiceId);

        boolean isStudent = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        if (isStudent) {
            if (!invoice.getStudentUserId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You are not authorized to view another student's payment history");
            }
        } else {
            validateHostelAccess(currentUser, invoice.getHostelId());
        }

        List<PaymentResponse> payments = financeService.getInvoicePayments(invoiceId);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }

    @GetMapping("/payments/{receiptNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN', 'STUDENT')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByReceipt(
            @PathVariable String receiptNumber,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        PaymentResponse response = financeService.getPaymentByReceiptNumber(receiptNumber);

        boolean isSuperAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (!isSuperAdmin && currentUser.getHostelId() != null && !currentUser.getHostelId().equals(response.getHostelId())) {
            throw new UnauthorizedException("Access denied: You are not authorized to view this payment receipt");
        }

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/hostels/{hostelId}/payments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOSTEL_ADMIN', 'WARDEN')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getHostelPayments(
            @PathVariable Long hostelId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        validateHostelAccess(currentUser, hostelId);

        List<PaymentResponse> payments = financeService.getHostelPayments(hostelId);
        return ResponseEntity.ok(ApiResponse.ok(payments));
    }

    // ==========================================
    // TENANT ISOLATION GUARD
    // ==========================================

    private void validateHostelAccess(UserPrincipal currentUser, Long targetHostelId) {
        boolean isSuperAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        if (!isSuperAdmin) {
            if (currentUser.getHostelId() == null || !currentUser.getHostelId().equals(targetHostelId)) {
                throw new UnauthorizedException("Access denied: You are not authorized to manage finances for this hostel");
            }
        }
    }
}
