package com.company.erp.sales.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.inventory.entity.StockLedgerEntity;
import com.company.erp.inventory.repository.StockLedgerRepository;
import com.company.erp.product.entity.ProductEntity;
import com.company.erp.product.repository.ProductRepository;
import com.company.erp.sales.dto.*;
import com.company.erp.sales.entity.SalesOrderEntity;
import com.company.erp.sales.entity.SalesOrderItemEntity;
import com.company.erp.sales.enums.SalesOrderStatus;
import com.company.erp.sales.repository.SalesOrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SalesOrderService {

    private final SalesOrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final StockLedgerRepository ledgerRepo;


    public SalesOrderService(SalesOrderRepository orderRepo,
                             ProductRepository productRepo,
                             StockLedgerRepository ledgerRepo) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
        this.ledgerRepo = ledgerRepo;
    }

    public SalesOrderResponse create(SalesOrderRequest req) {

        SalesOrderEntity order = new SalesOrderEntity();
        order.setCustomerName(req.customerName);
        order.setStatus(SalesOrderStatus.DRAFT);


        BigDecimal total = BigDecimal.ZERO;

        for (SalesOrderRequest.Item i : req.items) {

            ProductEntity product = productRepo.findById(i.productId)
                    .orElseThrow(() -> new NotFoundException("Product not found"));

            BigDecimal lineTotal =
                    product.getUnitPrice()
                            .multiply(BigDecimal.valueOf(i.quantity));

            SalesOrderItemEntity item = new SalesOrderItemEntity();
            item.setSalesOrder(order);
            item.setProduct(product);
            item.setQuantity(i.quantity);
            item.setUnitPrice(product.getUnitPrice());
            item.setLineTotal(lineTotal);

            order.getItems().add(item);
            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);

        SalesOrderEntity saved = orderRepo.save(order);

        SalesOrderResponse res = new SalesOrderResponse();
        res.id = saved.getId();
        res.customerName = saved.getCustomerName();
        res.status = saved.getStatus().name();
        res.totalAmount = saved.getTotalAmount();

        return res;
    }

    public void approve(Long orderId) {

        SalesOrderEntity order = orderRepo.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Sales order not found"));

        if (order.getStatus() != SalesOrderStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT orders can be approved");
        }

        order.setStatus(SalesOrderStatus.APPROVED);
    }

    @Transactional
    public void dispatch(Long orderId) {

        SalesOrderEntity order = orderRepo.findByIdWithItems(orderId)
                .orElseThrow(() -> new NotFoundException("Sales order not found"));

        if (order.getStatus() != SalesOrderStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED orders can be dispatched");
        }

        // 🔒 STOCK VALIDATION PHASE
        for (SalesOrderItemEntity item : order.getItems()) {

            ProductEntity product = productRepo.findByIdForUpdate(
                    item.getProduct().getId()
            ).orElseThrow(() ->
                    new NotFoundException("Product not found"));

            if (product.getCurrentStock() < item.getQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for product: " + product.getName()
                );
            }
        }

        // 🔻 STOCK DEDUCTION PHASE
        for (SalesOrderItemEntity item : order.getItems()) {

            ProductEntity product = productRepo.findByIdForUpdate(
                    item.getProduct().getId()
            ).get();

            int newStock = product.getCurrentStock() - item.getQuantity();

            product.setCurrentStock(newStock);

            StockLedgerEntity ledger = new StockLedgerEntity();
            ledger.setProduct(product);
            ledger.setChangeQty(-item.getQuantity());
            ledger.setResultingStock(newStock);
            ledger.setReferenceType("SALES_DISPATCH");
            ledger.setReferenceId(order.getId());
            ledger.setRemarks("Sales order dispatched");

            ledgerRepo.save(ledger);
        }

        // ✅ FINAL STATE CHANGE
        order.setStatus(SalesOrderStatus.DISPATCHED);
    }


    public List<SalesOrderListResponse> listAll() {

        return orderRepo.findAll()
                .stream()
                .map(order -> {
                    SalesOrderListResponse res = new SalesOrderListResponse();
                    res.id = order.getId();
                    res.customerName = order.getCustomerName();
                    res.status = order.getStatus().name();
                    res.totalAmount = order.getTotalAmount();
                    return res;
                })
                .toList();
    }


    public SalesOrderViewResponse getById(Long id) {

        SalesOrderEntity order = orderRepo.findByIdWithItems(id)
                .orElseThrow(() ->
                        new NotFoundException("Sales order not found"));

        SalesOrderViewResponse res = new SalesOrderViewResponse();
        res.id = order.getId();
        res.customerName = order.getCustomerName();
        res.status = order.getStatus().name();
        res.totalAmount = order.getTotalAmount();

        res.items = order.getItems()
                .stream()
                .map(item -> {
                    SalesOrderItemResponse i = new SalesOrderItemResponse();
                    i.productId = item.getProduct().getId();
                    i.productName = item.getProduct().getName();
                    i.quantity = item.getQuantity();
                    i.unitPrice = item.getUnitPrice();
                    i.lineTotal = item.getLineTotal();
                    return i;
                })
                .toList();

        return res;
    }

}
