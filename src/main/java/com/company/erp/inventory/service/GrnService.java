package com.company.erp.inventory.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.inventory.dto.GrnRequest;
import com.company.erp.inventory.dto.GrnResponse;
import com.company.erp.inventory.entity.GrnEntity;
import com.company.erp.inventory.entity.GrnItemEntity;
import com.company.erp.inventory.entity.StockLedgerEntity;
import com.company.erp.inventory.repository.GrnRepository;
import com.company.erp.inventory.repository.StockLedgerRepository;
import com.company.erp.product.entity.ProductEntity;
import com.company.erp.product.repository.ProductRepository;
import com.company.erp.purchase.entity.PurchaseOrderEntity;
import com.company.erp.purchase.entity.PurchaseOrderItemEntity;
import com.company.erp.purchase.enums.PurchaseOrderStatus;
import com.company.erp.purchase.repository.PurchaseOrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class GrnService {

    private final GrnRepository grnRepo;
    private final ProductRepository productRepo;
    private final StockLedgerRepository ledgerRepo;
    private final PurchaseOrderRepository poRepo;


    public GrnService(GrnRepository grnRepo,
                      ProductRepository productRepo,
                      StockLedgerRepository ledgerRepo,
                      PurchaseOrderRepository poRepo) {
        this.grnRepo = grnRepo;
        this.productRepo = productRepo;
        this.ledgerRepo = ledgerRepo;
        this.poRepo = poRepo;
    }

    public GrnResponse create(GrnRequest req) {

        GrnEntity grn = new GrnEntity();
        grn.setSupplierName(req.supplierName);

        for (GrnRequest.Item i : req.items) {

            ProductEntity product = productRepo.findByIdForUpdate(i.productId)
                    .orElseThrow(() ->
                            new NotFoundException("Product not found"));

            int newStock = product.getCurrentStock() + i.quantity;
            product.setCurrentStock(newStock);

            GrnItemEntity item = new GrnItemEntity();
            item.setGrn(grn);
            item.setProduct(product);
            item.setQuantity(i.quantity);

            grn.getItems().add(item);
        }

        GrnEntity savedGrn = grnRepo.save(grn);

        for (GrnItemEntity item : savedGrn.getItems()) {

            ProductEntity product = item.getProduct();

            StockLedgerEntity ledger = new StockLedgerEntity();
            ledger.setProduct(product);
            ledger.setChangeQty(item.getQuantity());
            ledger.setResultingStock(product.getCurrentStock());
            ledger.setReferenceType("GRN_INBOUND");
            ledger.setReferenceId(savedGrn.getId()); // ✅ NOT NULL
            ledger.setRemarks("Stock received via GRN");

            ledgerRepo.save(ledger);
        }

        GrnResponse res = new GrnResponse();
        res.id = savedGrn.getId();
        res.supplierName = savedGrn.getSupplierName();
        res.receivedAt = savedGrn.getReceivedAt().toString();

        return res;
    }

    @Transactional
    public GrnResponse createFromPo(GrnRequest req) {

        System.out.println("GRN START");

        System.out.println("PO ID = " + req.purchaseOrderId);

        PurchaseOrderEntity po = poRepo.findByIdWithItems(req.purchaseOrderId)
                .orElseThrow(() -> new RuntimeException("PO NOT FOUND"));

        System.out.println("PO STATUS = " + po.getStatus());
        System.out.println("PO ITEMS SIZE = " + po.getItems().size());



        if (po.getStatus() != PurchaseOrderStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED PO can receive GRN");
        }

        GrnEntity grn = new GrnEntity();
        grn.setPurchaseOrder(po);

        for (GrnRequest.Item i : req.items) {

            System.out.println("PROCESSING PRODUCT ID = " + i.productId);
            System.out.println("QTY = " + i.quantity);


            PurchaseOrderItemEntity poItem = po.findItemByProduct(i.productId);

            if (i.quantity > poItem.getRemainingQty()) {
                throw new BadRequestException("GRN qty exceeds PO qty");
            }



            ProductEntity product = productRepo.findByIdForUpdate(i.productId).get();
            System.out.println("CURRENT STOCK = " + product.getCurrentStock());
            int newStock = product.getCurrentStock() + i.quantity;
            product.setCurrentStock(newStock);

            // GRN item
            GrnItemEntity gi = new GrnItemEntity();
            gi.setGrn(grn);
            gi.setProduct(product);
            gi.setQuantity(i.quantity);
            grn.getItems().add(gi);

            // Ledger
            StockLedgerEntity ledger = new StockLedgerEntity();
            ledger.setProduct(product);
            ledger.setChangeQty(i.quantity);
            ledger.setResultingStock(newStock);
            ledger.setReferenceType("PO_GRN");
            ledger.setReferenceId(po.getId());
            ledgerRepo.save(ledger);
            System.out.println("LEDGER SAVED");

            poItem.addReceivedQty(i.quantity);
        }

        if (po.isFullyReceived()) {
            po.setStatus(PurchaseOrderStatus.RECEIVED);
        }

        GrnEntity saved = grnRepo.save(grn);

        GrnResponse res = new GrnResponse();
        res.id = saved.getId();
        return res;

    }

}
