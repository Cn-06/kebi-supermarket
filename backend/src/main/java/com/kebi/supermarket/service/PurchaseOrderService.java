package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.PurchaseOrder;
import com.kebi.supermarket.entity.PurchaseOrderItem;

import java.util.List;

public interface PurchaseOrderService {
    PurchaseOrder getById(Long id);
    PurchaseOrder getByOrderNo(String orderNo);
    List<PurchaseOrder> getAll();
    List<PurchaseOrder> getByStatus(String status);
    List<PurchaseOrder> getBySupplierId(Long supplierId);
    PurchaseOrder save(PurchaseOrder order, List<PurchaseOrderItem> items);
    PurchaseOrder update(PurchaseOrder order);
    void delete(Long id);
    void updateStatus(Long id, String status);
    List<PurchaseOrderItem> getOrderItems(Long orderId);
}