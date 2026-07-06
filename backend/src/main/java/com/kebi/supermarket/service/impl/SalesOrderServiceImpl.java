package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.SalesOrder;
import com.kebi.supermarket.entity.SalesOrderItem;
import com.kebi.supermarket.exception.InsufficientStockException;
import com.kebi.supermarket.mapper.SalesOrderItemMapper;
import com.kebi.supermarket.mapper.SalesOrderMapper;
import com.kebi.supermarket.service.InventoryService;
import com.kebi.supermarket.service.SalesOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SalesOrderServiceImpl implements SalesOrderService {
    
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final InventoryService inventoryService;
    
    public SalesOrderServiceImpl(SalesOrderMapper salesOrderMapper, 
                                 SalesOrderItemMapper salesOrderItemMapper,
                                 InventoryService inventoryService) {
        this.salesOrderMapper = salesOrderMapper;
        this.salesOrderItemMapper = salesOrderItemMapper;
        this.inventoryService = inventoryService;
    }
    
    @Override
    public SalesOrder getById(Long id) {
        return salesOrderMapper.selectById(id);
    }
    
    @Override
    public SalesOrder getByOrderNo(String orderNo) {
        return salesOrderMapper.selectByOrderNo(orderNo);
    }
    
    @Override
    public List<SalesOrder> getAll() {
        return salesOrderMapper.selectAll();
    }
    
    @Override
    public List<SalesOrder> getByStatus(String status) {
        return salesOrderMapper.selectByStatus(status);
    }
    
    @Override
    public List<SalesOrder> getByMemberId(Long memberId) {
        return salesOrderMapper.selectByMemberId(memberId);
    }
    
    @Override
    @Transactional
    public SalesOrder save(SalesOrder order, List<SalesOrderItem> items) {
        if (order.getId() == null) {
            log.info("创建销售订单: memberId={}, 商品数量={}, 总金额={}", 
                order.getMemberId(), items.size(), order.getTotalAmount());
            
            Long defaultWarehouseId = 1L;
            
            for (SalesOrderItem item : items) {
                if (!inventoryService.checkStock(item.getProductId(), defaultWarehouseId, item.getQuantity())) {
                    log.error("库存不足: productId={}, 需要数量={}", item.getProductId(), item.getQuantity());
                    throw new InsufficientStockException("商品库存不足: productId=" + item.getProductId());
                }
            }
            
            String orderNo = generateOrderNo();
            order.setOrderNo(orderNo);
            order.setStatus("PENDING");
            salesOrderMapper.insert(order);
            
            log.info("订单创建成功: orderNo={}, orderId={}", orderNo, order.getId());
            
            for (SalesOrderItem item : items) {
                item.setOrderId(order.getId());
                salesOrderItemMapper.insert(item);
                
                inventoryService.decreaseStock(item.getProductId(), defaultWarehouseId, item.getQuantity());
                log.info("库存扣减: productId={}, quantity={}, warehouseId={}", 
                    item.getProductId(), item.getQuantity(), defaultWarehouseId);
            }
        } else {
            log.info("更新销售订单: orderId={}, status={}", order.getId(), order.getStatus());
            salesOrderMapper.update(order);
        }
        return order;
    }
    
    @Override
    public SalesOrder update(SalesOrder order) {
        salesOrderMapper.update(order);
        return salesOrderMapper.selectById(order.getId());
    }
    
    @Override
    @Transactional
    public void delete(Long id) {
        log.info("删除销售订单: orderId={}", id);
        
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order != null && "PENDING".equals(order.getStatus())) {
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(id);
            Long defaultWarehouseId = 1L;
            
            for (SalesOrderItem item : items) {
                inventoryService.increaseStock(item.getProductId(), defaultWarehouseId, item.getQuantity());
                log.info("库存恢复: productId={}, quantity={}, warehouseId={}", 
                    item.getProductId(), item.getQuantity(), defaultWarehouseId);
            }
        }
        
        salesOrderItemMapper.deleteByOrderId(id);
        salesOrderMapper.delete(id);
        
        log.info("订单删除成功: orderId={}", id);
    }
    
    @Override
    public void updateStatus(Long id, String status) {
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order != null) {
            String oldStatus = order.getStatus();
            order.setStatus(status);
            salesOrderMapper.update(order);
            log.info("订单状态更新: orderId={}, oldStatus={}, newStatus={}", id, oldStatus, status);
        }
    }
    
    @Override
    public List<SalesOrderItem> getOrderItems(Long orderId) {
        return salesOrderItemMapper.selectByOrderId(orderId);
    }
    
    private String generateOrderNo() {
        return "SO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    @Override
    public BigDecimal getTotalAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return salesOrderMapper.sumAmountByTimeRange(startTime, endTime);
    }

    @Override
    public int getCountByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        Integer count = salesOrderMapper.countByTimeRange(startTime, endTime);
        return count != null ? count : 0;
    }

    @Override
    public List<Map<String, Object>> getSalesTrend(int days) {
        return salesOrderMapper.getSalesTrend(days);
    }

    @Override
    public List<Map<String, Object>> getCategorySales(LocalDateTime startTime, LocalDateTime endTime) {
        return salesOrderMapper.getCategorySales(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getLatestOrders(int limit) {
        return salesOrderMapper.getLatestOrders(limit);
    }

    @Override
    public List<Map<String, Object>> getTopProducts(LocalDateTime startTime, LocalDateTime endTime, int limit) {
        return salesOrderMapper.getTopProducts(startTime, endTime, limit);
    }
}