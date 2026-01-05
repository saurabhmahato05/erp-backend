package com.company.erp.inventory.entity;

import com.company.erp.inventory.entity.GrnEntity;
import com.company.erp.product.entity.ProductEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "grn_items")
public class GrnItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "grn_id")
    private GrnEntity grn;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @Column(nullable = false)
    private Integer quantity;

    // getters & setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GrnEntity getGrn() {
        return grn;
    }

    public void setGrn(GrnEntity grn) {
        this.grn = grn;
    }

    public ProductEntity getProduct() {
        return product;
    }

    public void setProduct(ProductEntity product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
