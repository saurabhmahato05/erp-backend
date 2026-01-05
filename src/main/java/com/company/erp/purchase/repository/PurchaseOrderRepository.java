package com.company.erp.purchase.repository;

import com.company.erp.purchase.entity.PurchaseOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PurchaseOrderRepository
        extends JpaRepository<PurchaseOrderEntity, Long> {
    @Query("""
        SELECT p FROM PurchaseOrderEntity p
        LEFT JOIN FETCH p.items i
        LEFT JOIN FETCH i.product
        WHERE p.id = :id
    """)
    Optional<PurchaseOrderEntity> findByIdWithItems(@Param("id") Long id);
}
