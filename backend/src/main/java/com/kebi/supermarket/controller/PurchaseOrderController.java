package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.PurchaseOrder;
import com.kebi.supermarket.entity.PurchaseOrderItem;
import com.kebi.supermarket.service.PurchaseOrderService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {
    
    private final PurchaseOrderService purchaseOrderService;
    
    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllPurchaseOrders(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<PurchaseOrder> allOrders = purchaseOrderService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allOrders = allOrders.stream()
                    .filter(o -> (o.getOrderNo() != null && o.getOrderNo().toLowerCase().contains(lowerKeyword)) ||
                                 (o.getSupplierName() != null && o.getSupplierName().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allOrders.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<PurchaseOrder> pageOrders;
        if (start >= total) {
            pageOrders = new ArrayList<>();
        } else {
            pageOrders = allOrders.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageOrders);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<PurchaseOrder> getPurchaseOrderById(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        if (order != null) {
            return Result.success(order);
        }
        return Result.error(404, "采购订单不存在");
    }
    
    @GetMapping("/status/{status}")
    public Result<List<PurchaseOrder>> getPurchaseOrdersByStatus(@PathVariable String status) {
        return Result.success(purchaseOrderService.getByStatus(status));
    }
    
    @GetMapping("/supplier/{supplierId}")
    public Result<List<PurchaseOrder>> getPurchaseOrdersBySupplierId(@PathVariable Long supplierId) {
        return Result.success(purchaseOrderService.getBySupplierId(supplierId));
    }
    
    @GetMapping("/{id}/items")
    public Result<List<PurchaseOrderItem>> getPurchaseOrderItems(@PathVariable Long id) {
        return Result.success(purchaseOrderService.getOrderItems(id));
    }
    
    @PostMapping
    public Result<PurchaseOrder> createPurchaseOrder(@RequestBody Map<String, Object> request) {
        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierId(((Number) request.get("supplierId")).longValue());
        order.setWarehouseId(((Number) request.get("warehouseId")).longValue());
        order.setTotalAmount(((Number) request.get("totalAmount")).doubleValue());
        order.setStatus("PENDING");
        order.setRemark((String) request.get("remark"));
        if (request.containsKey("createdBy")) {
            order.setCreatedBy(((Number) request.get("createdBy")).longValue());
        }
        
        List<PurchaseOrderItem> items = ((List<Map<String, Object>>) request.get("items")).stream()
            .map(item -> {
                PurchaseOrderItem poi = new PurchaseOrderItem();
                poi.setProductId(((Number) item.get("productId")).longValue());
                poi.setQuantity(((Number) item.get("quantity")).intValue());
                poi.setUnitPrice(((Number) item.get("unitPrice")).doubleValue());
                poi.setAmount(((Number) item.get("amount")).doubleValue());
                poi.setReceivedQuantity(0);
                return poi;
            })
            .collect(Collectors.toList());
        
        PurchaseOrder savedOrder = purchaseOrderService.save(order, items);
        return Result.success("创建成功", savedOrder);
    }
    
    @PutMapping("/{id}")
    public Result<PurchaseOrder> updatePurchaseOrder(@PathVariable Long id, @RequestBody PurchaseOrder order) {
        order.setId(id);
        PurchaseOrder updatedOrder = purchaseOrderService.update(order);
        return Result.success("更新成功", updatedOrder);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deletePurchaseOrder(@PathVariable Long id) {
        purchaseOrderService.delete(id);
        return Result.successWithMessage("删除成功");
    }
    
    @PutMapping("/{id}/status")
    public Result<Void> updatePurchaseOrderStatus(@PathVariable Long id, @RequestParam String status) {
        purchaseOrderService.updateStatus(id, status);
        return Result.successWithMessage("状态更新成功");
    }
}