1. POST - http://localhost:8080/api/auth/login
200 ok - JWT token returned
Role = ADMIN




2. POST /api/products(ADMIN){
  "name": "Laptop Dell",
  "sku": "LAP-DEL-001",
  "unitPrice": 75000,
  "reorderLevel": 5
}

200 ok - Product created

currentStock = 0

isActive = true




3. GET /api/products
Only is_active = true products returned

SKU uniqueness enforced - with no token, 401 error : with purchase token, 403 error




4. POST /api/purchase-orders
{
  "supplierName": "DEF Traders",
  "expectedDeliveryDate": "2026-01-15",
  "items": [
    {
      "productId": 1,
      "quantity": 50,
      "unitPrice": 70000
    }
  ]
}
PO created

 Status = DRAFT

 Total amount auto-calculated



5. PUT /api/purchase-orders/{id}/approve
Status changes to APPROVED

 Cannot approve twice

 Non-admin(purchase) → 403


6. POST /api/grns
{
  "purchaseOrderId": 5,
  "items": [
    {
      "productId": 1,
      "quantity": 30
    }
  ]
}
GRN created

 Stock increased by 30

 Ledger entry type = IN

 PO partially received




7. GET /api/products
currentStock reflects GRN

No negative stock allowed




8. GET /api/stock-ledger
IN entry exists

 Correct referenceId (GRN)

 Quantities correct




9. POST /api/customers(SALES)
creates customer id


10. POST /api/sales-orders
Stock availability checked

 Status = DRAFT

 Total auto-calculated





11. PUT /api/sales-orders/1/approve(ADMIN)
Status = APPROVED

 Cannot approve twice



12. PUT /api/sales-orders/1/dispatch(ADMIN)
Status = DISPATCHED

 Stock reduced

 Ledger entry type = OUT




13. POST /api/invoices/{sales-order-id}
Invoice created

 Linked to sales order

 Tax applied

 Status = UNPAID



14. POST /api/payments/invoice/{invoice-id}
{
  "amount": 590000.00,
  "paymentMode": "CASH",
  "referenceNo": "TXN-2026-001"
}

200 ok
status - PAID




