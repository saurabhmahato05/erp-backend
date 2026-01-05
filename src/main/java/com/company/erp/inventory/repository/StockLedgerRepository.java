package com.company.erp.inventory.repository;

import com.company.erp.inventory.entity.StockLedgerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockLedgerRepository
        extends JpaRepository<StockLedgerEntity, Long> {
    List<StockLedgerEntity> findByProductIdOrderByCreatedAtDesc(Long productId);

    List<StockLedgerEntity> findAllByOrderByCreatedAtDesc();
}
