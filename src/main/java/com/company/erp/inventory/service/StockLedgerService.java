package com.company.erp.inventory.service;

import com.company.erp.inventory.dto.StockLedgerResponse;
import com.company.erp.inventory.entity.StockLedgerEntity;
import com.company.erp.inventory.repository.StockLedgerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StockLedgerService {

    private final StockLedgerRepository ledgerRepo;

    public StockLedgerService(StockLedgerRepository ledgerRepo) {
        this.ledgerRepo = ledgerRepo;
    }

    public List<StockLedgerResponse> getByProduct(Long productId) {

        return ledgerRepo
                .findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::map)
                .toList();
    }

    public List<StockLedgerResponse> getAll() {

        return ledgerRepo
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::map)
                .toList();
    }

    private StockLedgerResponse map(StockLedgerEntity e) {

        StockLedgerResponse r = new StockLedgerResponse();
        r.id = e.getId();
        r.productId = e.getProduct().getId();
        r.productName = e.getProduct().getName();
        r.changeQty = e.getChangeQty();
        r.resultingStock = e.getResultingStock();
        r.referenceType = e.getReferenceType();
        r.referenceId = e.getReferenceId();
        r.remarks = e.getRemarks();
        r.createdAt = e.getCreatedAt().toString();

        return r;
    }
}
