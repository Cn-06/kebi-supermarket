package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.SalesOrder;
import com.kebi.supermarket.entity.SalesOrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalesOrderService {
    SalesOrder getById(Long id);
    SalesOrder getByOrderNo(String orderNo);
    List<SalesOrder> getAll();
    List<SalesOrder> getByStatus(String status);
    List<SalesOrder> getByMemberId(Long memberId);
    SalesOrder save(SalesOrder order, List<SalesOrderItem> items);
    SalesOrder update(SalesOrder order);
    void delete(Long id);
    void updateStatus(Long id, String status);
    List<SalesOrderItem> getOrderItems(Long orderId);
    
    BigDecimal getTotalAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    int getCountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getSalesTrend(int days);
    List<Map<String, Object>> getCategorySales(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getLatestOrders(int limit);
    List<Map<String, Object>> getTopProducts(LocalDateTime startTime, LocalDateTime endTime, int limit);
}