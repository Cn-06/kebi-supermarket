package com.kebi.supermarket.controller;

import com.kebi.supermarket.dto.SalesOrderDTO;
import com.kebi.supermarket.entity.SalesOrder;
import com.kebi.supermarket.entity.SalesOrderItem;
import com.kebi.supermarket.service.SalesOrderService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {
    
    private final SalesOrderService salesOrderService;
    
    public SalesOrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllSalesOrders(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<SalesOrder> allOrders = salesOrderService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allOrders = allOrders.stream()
                    .filter(o -> (o.getOrderNo() != null && o.getOrderNo().toLowerCase().contains(lowerKeyword)) ||
                                 (o.getMemberName() != null && o.getMemberName().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allOrders.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<SalesOrder> pageOrders;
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
    public Result<SalesOrder> getSalesOrderById(@PathVariable Long id) {
        SalesOrder order = salesOrderService.getById(id);
        if (order != null) {
            return Result.success(order);
        }
        return Result.error(404, "销售订单不存在");
    }
    
    @GetMapping("/status/{status}")
    public Result<List<SalesOrder>> getSalesOrdersByStatus(@PathVariable String status) {
        return Result.success(salesOrderService.getByStatus(status));
    }
    
    @GetMapping("/member/{memberId}")
    public Result<List<SalesOrder>> getSalesOrdersByMemberId(@PathVariable Long memberId) {
        return Result.success(salesOrderService.getByMemberId(memberId));
    }
    
    @GetMapping("/{id}/items")
    public Result<List<SalesOrderItem>> getSalesOrderItems(@PathVariable Long id) {
        return Result.success(salesOrderService.getOrderItems(id));
    }
    
    @PostMapping
    public Result<SalesOrder> createSalesOrder(@Valid @RequestBody SalesOrderDTO orderDTO) {
        SalesOrder order = new SalesOrder();
        order.setMemberId(orderDTO.getMemberId());
        order.setTotalAmount(orderDTO.getTotalAmount().doubleValue());
        order.setDiscountAmount(orderDTO.getDiscountAmount() != null ? orderDTO.getDiscountAmount().doubleValue() : 0);
        order.setPayAmount(orderDTO.getPayAmount().doubleValue());
        order.setPayMethod(orderDTO.getPayMethod());
        order.setStatus("PENDING");
        order.setRemark(orderDTO.getRemark());
        
        List<SalesOrderItem> items = orderDTO.getItems().stream()
                .map(itemDTO -> {
                    SalesOrderItem item = new SalesOrderItem();
                    item.setProductId(itemDTO.getProductId());
                    item.setQuantity(itemDTO.getQuantity());
                    item.setUnitPrice(itemDTO.getUnitPrice().doubleValue());
                    item.setAmount(itemDTO.getAmount().doubleValue());
                    return item;
                })
                .collect(Collectors.toList());
        
        SalesOrder savedOrder = salesOrderService.save(order, items);
        return Result.success(savedOrder);
    }
    
    @PutMapping("/{id}")
    public Result<SalesOrder> updateSalesOrder(@PathVariable Long id, @RequestBody SalesOrder order) {
        order.setId(id);
        SalesOrder updatedOrder = salesOrderService.update(order);
        return Result.success(updatedOrder);
    }
    
    @PutMapping("/{id}/status")
    public Result<Void> updateSalesOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        salesOrderService.updateStatus(id, status);
        return Result.success(null);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteSalesOrder(@PathVariable Long id) {
        salesOrderService.delete(id);
        return Result.success(null);
    }
}