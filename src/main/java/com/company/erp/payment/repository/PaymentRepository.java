package com.company.erp.payment.repository;

import com.company.erp.payment.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    boolean existsByInvoiceId(Long invoiceId);
}
