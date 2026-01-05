package com.company.erp.purchase.entity;

import com.company.erp.purchase.enums.PurchaseOrderStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String supplierName;


    @Enumerated(EnumType.STRING)
    private PurchaseOrderStatus status;

    private LocalDate expectedDeliveryDate;

    private BigDecimal totalAmount;

    @OneToMany(
            mappedBy = "purchaseOrder",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PurchaseOrderItemEntity> items = new ArrayList<>();

    // getters & setters


    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }



    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseOrderStatus status) {
        this.status = status;
    }

    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<PurchaseOrderItemEntity> getItems() {
        return items;
    }

    public void setItems(List<PurchaseOrderItemEntity> items) {
        this.items = items;
    }

    public PurchaseOrderItemEntity findItemByProduct(Long productId) {

        return this.items.stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not part of Purchase Order"
                        )
                );
    }

    public boolean isFullyReceived() {

        return this.items.stream()
                .allMatch(item ->
                        item.getReceivedQty() >= item.getQuantity()
                );
    }


}
