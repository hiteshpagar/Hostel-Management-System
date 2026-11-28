package com.hms.modules.finance.service;

import com.hms.common.enums.InvoiceStatus;
import com.hms.modules.finance.dto.CreateInvoiceRequest;
import com.hms.modules.finance.dto.InvoiceResponse;
import com.hms.modules.finance.dto.PaymentResponse;
import com.hms.modules.finance.dto.RecordPaymentRequest;

import java.util.List;

public interface FinanceService {

    InvoiceResponse createInvoice(Long hostelId, CreateInvoiceRequest request);

    PaymentResponse recordPayment(Long invoiceId, RecordPaymentRequest request, Long recordedByUserId);

    InvoiceResponse getInvoiceById(Long invoiceId);

    List<InvoiceResponse> getHostelInvoices(Long hostelId, InvoiceStatus status, String search);

    List<InvoiceResponse> getMyInvoices(Long studentUserId);

    List<PaymentResponse> getHostelPayments(Long hostelId);

    List<PaymentResponse> getInvoicePayments(Long invoiceId);

    PaymentResponse getPaymentByReceiptNumber(String receiptNumber);
}
