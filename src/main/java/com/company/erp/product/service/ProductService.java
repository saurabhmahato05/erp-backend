package com.company.erp.product.service;

import com.company.erp.common.exception.BadRequestException;
import com.company.erp.common.exception.NotFoundException;
import com.company.erp.product.dto.ProductRequest;
import com.company.erp.product.dto.ProductResponse;
import com.company.erp.product.entity.ProductEntity;
import com.company.erp.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    // CREATE (already exists)
    public ProductResponse create(ProductRequest req) {
        if (repo.existsBySku(req.sku)) {
            throw new BadRequestException("SKU already exists");
        }

        ProductEntity p = new ProductEntity();
        mapToEntity(req, p);
        p.setCurrentStock(0);
        ProductEntity saved = repo.save(p);


        return mapToResponse(saved);
    }

    // READ
    public List<ProductResponse> getAll() {
        return repo.findAll().stream()
                .filter(ProductEntity::getActive)
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE
    public ProductResponse update(Long id, ProductRequest req) {

        ProductEntity p = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        // SKU update rule
        if (!p.getSku().equals(req.sku) && repo.existsBySku(req.sku)) {
            throw new BadRequestException("SKU already exists");
        }

        mapToEntity(req, p);

        return mapToResponse(repo.save(p));
    }

    // DELETE (SOFT)
    public void delete(Long id) {
        ProductEntity p = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        p.setActive(false);
        repo.save(p);
    }

    // ===== Helpers =====
    private void mapToEntity(ProductRequest req, ProductEntity p) {
        p.setName(req.name);
        p.setSku(req.sku);
        p.setUnitPrice(req.unitPrice);
        p.setReorderLevel(req.reorderLevel != null ? req.reorderLevel : 0);
    }

    private ProductResponse mapToResponse(ProductEntity p) {
        ProductResponse r = new ProductResponse();
        r.id = p.getId();
        r.name = p.getName();
        r.sku = p.getSku();
        r.unitPrice = p.getUnitPrice();
        r.reorderLevel = p.getReorderLevel();
        r.currentStock = p.getCurrentStock();
        return r;
    }
}
