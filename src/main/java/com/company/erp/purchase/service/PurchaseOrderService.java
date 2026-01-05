package com.company.erp.purchase.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.product.entity.ProductEntity;
import com.company.erp.product.repository.ProductRepository;
import com.company.erp.purchase.dto.PurchaseOrderRequest;
import com.company.erp.purchase.dto.PurchaseOrderResponse;
import com.company.erp.purchase.entity.PurchaseOrderEntity;
import com.company.erp.purchase.entity.PurchaseOrderItemEntity;
import com.company.erp.purchase.enums.PurchaseOrderStatus;
import com.company.erp.purchase.repository.PurchaseOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository poRepo;
    private final ProductRepository productRepo;

    public PurchaseOrderService(PurchaseOrderRepository poRepo,
                                ProductRepository productRepo) {
        this.poRepo = poRepo;
        this.productRepo = productRepo;
    }

    public PurchaseOrderResponse create(PurchaseOrderRequest req) {

        PurchaseOrderEntity po = new PurchaseOrderEntity();
        po.setSupplierName(req.supplierName);
        po.setStatus(PurchaseOrderStatus.DRAFT);
        po.setExpectedDeliveryDate(req.expectedDeliveryDate);

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseOrderRequest.Item i : req.items) {

            ProductEntity product = productRepo.findById(i.productId)
                    .orElseThrow(() ->
                            new NotFoundException("Product not found"));

            BigDecimal lineTotal =
                    i.unitPrice.multiply(BigDecimal.valueOf(i.quantity));

            PurchaseOrderItemEntity item = new PurchaseOrderItemEntity();
            item.setPurchaseOrder(po);
            item.setProduct(product);
            item.setQuantity(i.quantity);
            item.setUnitPrice(i.unitPrice);
            item.setLineTotal(lineTotal);

            po.getItems().add(item);
            total = total.add(lineTotal);
        }

        po.setTotalAmount(total);

        PurchaseOrderEntity saved = poRepo.save(po);

        PurchaseOrderResponse res = new PurchaseOrderResponse();
        res.id = saved.getId();
        res.status = saved.getStatus().name();
        res.totalAmount = saved.getTotalAmount();

        return res;
    }

    public void approve(Long id) {

        PurchaseOrderEntity po = poRepo.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Purchase order not found"));

        if (po.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT POs can be approved");
        }

        po.setStatus(PurchaseOrderStatus.APPROVED);
    }
}
