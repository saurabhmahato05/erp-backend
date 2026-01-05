package com.company.erp.invoice.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.invoice.dto.InvoiceItemViewResponse;
import com.company.erp.invoice.dto.InvoiceResponse;
import com.company.erp.invoice.dto.InvoiceViewResponse;
import com.company.erp.invoice.entity.InvoiceEntity;
import com.company.erp.invoice.entity.InvoiceItemEntity;
import com.company.erp.invoice.repository.InvoiceRepository;
import com.company.erp.sales.entity.SalesOrderEntity;
import com.company.erp.sales.entity.SalesOrderItemEntity;
import com.company.erp.sales.enums.SalesOrderStatus;
import com.company.erp.sales.repository.SalesOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final SalesOrderRepository orderRepo;

    public InvoiceService(InvoiceRepository invoiceRepo,
                          SalesOrderRepository orderRepo) {
        this.invoiceRepo = invoiceRepo;
        this.orderRepo = orderRepo;
    }

    public InvoiceResponse generate(Long salesOrderId) {

        SalesOrderEntity order = orderRepo.findByIdWithItems(salesOrderId)
                .orElseThrow(() -> new NotFoundException("Sales order not found"));

        if (order.getStatus() != SalesOrderStatus.DISPATCHED) {
            throw new BadRequestException("Invoice can be generated only for DISPATCHED orders");
        }

        if (invoiceRepo.existsBySalesOrderId(salesOrderId)) {
            throw new BadRequestException("Invoice already generated for this sales order");
        }

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setSalesOrder(order);
        invoice.setInvoiceNumber("INV-" + System.currentTimeMillis());
        invoice.setStatus("UNPAID");

        BigDecimal subtotal = BigDecimal.ZERO;

        for (SalesOrderItemEntity soItem : order.getItems()) {

            BigDecimal lineTotal = soItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(soItem.getQuantity()));

            InvoiceItemEntity ii = new InvoiceItemEntity();
            ii.setInvoice(invoice);
            ii.setProduct(soItem.getProduct());
            ii.setQuantity(soItem.getQuantity());
            ii.setUnitPrice(soItem.getUnitPrice());
            ii.setLineTotal(lineTotal);

            invoice.getItems().add(ii);
            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal tax = subtotal.multiply(new BigDecimal("0.18")); // 18% GST
        BigDecimal total = subtotal.add(tax);

        invoice.setSubtotal(subtotal);
        invoice.setTax(tax);
        invoice.setTotal(total);

        InvoiceEntity saved = invoiceRepo.save(invoice);

        InvoiceResponse res = new InvoiceResponse();
        res.id = saved.getId();
        res.invoiceNumber = saved.getInvoiceNumber();
        res.subtotal = saved.getSubtotal();
        res.tax = saved.getTax();
        res.total = saved.getTotal();
        res.status = saved.getStatus();

        return res;
    }

    @Transactional(readOnly = true)
    public InvoiceViewResponse getById(Long invoiceId) {

        InvoiceEntity invoice = invoiceRepo.findByIdWithItems(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        InvoiceViewResponse res = new InvoiceViewResponse();
        res.id = invoice.getId();
        res.invoiceNumber = invoice.getInvoiceNumber();
        res.status = invoice.getStatus();
        res.subtotal = invoice.getSubtotal();
        res.tax = invoice.getTax();
        res.total = invoice.getTotal();
        res.createdAt = invoice.getCreatedAt().toString();

        res.items = invoice.getItems().stream().map(ii -> {
            InvoiceItemViewResponse i = new InvoiceItemViewResponse();
            i.productId = ii.getProduct().getId();
            i.productName = ii.getProduct().getName();
            i.quantity = ii.getQuantity();
            i.unitPrice = ii.getUnitPrice();
            i.lineTotal = ii.getLineTotal();
            return i;
        }).toList();

        return res;
    }

}
