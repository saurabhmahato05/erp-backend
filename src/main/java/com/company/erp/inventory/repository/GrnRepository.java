package com.company.erp.inventory.repository;

import com.company.erp.inventory.entity.GrnEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrnRepository extends JpaRepository<GrnEntity, Long> {}