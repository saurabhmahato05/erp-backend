package com.company.erp.invoice.repository;

import com.company.erp.invoice.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    boolean existsBySalesOrderId(Long salesOrderId);

    Optional<InvoiceEntity> findBySalesOrderId(Long salesOrderId);

    @Query("""
    SELECT i FROM InvoiceEntity i
    LEFT JOIN FETCH i.items ii
    LEFT JOIN FETCH ii.product
    WHERE i.id = :id
""")
    Optional<InvoiceEntity> findByIdWithItems(@Param("id") Long id);

}
