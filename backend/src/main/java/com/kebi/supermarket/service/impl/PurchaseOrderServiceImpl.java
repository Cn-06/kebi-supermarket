package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.PurchaseOrder;
import com.kebi.supermarket.entity.PurchaseOrderItem;
import com.kebi.supermarket.mapper.PurchaseOrderItemMapper;
import com.kebi.supermarket.mapper.PurchaseOrderMapper;
import com.kebi.supermarket.service.PurchaseOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {
    
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderItemMapper purchaseOrderItemMapper;
    
    public PurchaseOrderServiceImpl(PurchaseOrderMapper purchaseOrderMapper, 
                                   PurchaseOrderItemMapper purchaseOrderItemMapper) {
        this.purchaseOrderMapper = purchaseOrderMapper;
        this.purchaseOrderItemMapper = purchaseOrderItemMapper;
    }
    
    @Override
    public PurchaseOrder getById(Long id) {
        return purchaseOrderMapper.selectById(id);
    }
    
    @Override
    public PurchaseOrder getByOrderNo(String orderNo) {
        return purchaseOrderMapper.selectByOrderNo(orderNo);
    }
    
    @Override
    public List<PurchaseOrder> getAll() {
        return purchaseOrderMapper.selectAll();
    }
    
    @Override
    public List<PurchaseOrder> getByStatus(String status) {
        return purchaseOrderMapper.selectByStatus(status);
    }
    
    @Override
    public List<PurchaseOrder> getBySupplierId(Long supplierId) {
        return purchaseOrderMapper.selectBySupplierId(supplierId);
    }
    
    @Override
    @Transactional
    public PurchaseOrder save(PurchaseOrder order, List<PurchaseOrderItem> items) {
        if (order.getId() == null) {
            String orderNo = generateOrderNo();
            order.setOrderNo(orderNo);
            purchaseOrderMapper.insert(order);
            
            for (PurchaseOrderItem item : items) {
                item.setOrderId(order.getId());
                purchaseOrderItemMapper.insert(item);
            }
        } else {
            purchaseOrderMapper.update(order);
        }
        return order;
    }
    
    @Override
    public PurchaseOrder update(PurchaseOrder order) {
        purchaseOrderMapper.update(order);
        return purchaseOrderMapper.selectById(order.getId());
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        purchaseOrderItemMapper.deleteByOrderId(id);
        purchaseOrderMapper.delete(id);
    }
    
    @Override
    public void updateStatus(Long id, String status) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order != null) {
            order.setStatus(status);
            purchaseOrderMapper.update(order);
        }
    }
    
    @Override
    public List<PurchaseOrderItem> getOrderItems(Long orderId) {
        return purchaseOrderItemMapper.selectByOrderId(orderId);
    }
    
    private String generateOrderNo() {
        return "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}