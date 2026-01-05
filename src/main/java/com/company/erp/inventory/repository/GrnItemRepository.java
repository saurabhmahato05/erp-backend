package com.company.erp.inventory.repository;

import com.company.erp.inventory.entity.GrnItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrnItemRepository extends JpaRepository<GrnItemEntity, Long> {}