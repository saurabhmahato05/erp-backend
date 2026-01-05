package com.company.erp.sales.entity;

import com.company.erp.common.BaseEntity;
import com.company.erp.sales.enums.SalesOrderStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_orders")
public class SalesOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalesOrderStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(
            mappedBy = "salesOrder",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<SalesOrderItemEntity> items = new ArrayList<>();

    // ===== GETTERS =====
    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public SalesOrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<SalesOrderItemEntity> getItems() {
        return items;
    }

    // ===== SETTERS =====
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setStatus(SalesOrderStatus status) {
        this.status = status;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
