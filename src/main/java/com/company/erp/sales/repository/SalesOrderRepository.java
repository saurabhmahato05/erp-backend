package com.company.erp.sales.repository;

import com.company.erp.sales.entity.SalesOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrderEntity, Long> {

    @Query("""
        SELECT o FROM SalesOrderEntity o
        LEFT JOIN FETCH o.items i
        LEFT JOIN FETCH i.product
        WHERE o.id = :id
    """)
    Optional<SalesOrderEntity> findByIdWithItems(@Param("id") Long id);
}

