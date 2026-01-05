package com.company.erp.payment.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.invoice.entity.InvoiceEntity;
import com.company.erp.invoice.repository.InvoiceRepository;
import com.company.erp.payment.dto.PaymentRequest;
import com.company.erp.payment.entity.PaymentEntity;
import com.company.erp.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final InvoiceRepository invoiceRepo;

    public PaymentService(PaymentRepository paymentRepo,
                          InvoiceRepository invoiceRepo) {
        this.paymentRepo = paymentRepo;
        this.invoiceRepo = invoiceRepo;
    }

    public void pay(Long invoiceId, PaymentRequest req) {

        InvoiceEntity invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        if (!"UNPAID".equals(invoice.getStatus())) {
            throw new BadRequestException("Invoice is already paid");
        }

        if (paymentRepo.existsByInvoiceId(invoiceId)) {
            throw new BadRequestException("Payment already recorded");
        }

        if (invoice.getTotal().compareTo(req.amount) != 0) {
            throw new BadRequestException("Payment amount must equal invoice total");
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setInvoice(invoice);
        payment.setAmount(req.amount);
        payment.setPaymentMode(req.paymentMode);
        payment.setReferenceNo(req.referenceNo);

        paymentRepo.save(payment);

        // 🔒 FINAL STATE CHANGE
        invoice.setStatus("PAID");
    }
}
