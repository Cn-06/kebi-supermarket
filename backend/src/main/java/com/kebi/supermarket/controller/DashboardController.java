package com.kebi.supermarket.controller;

import com.kebi.supermarket.service.*;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final SalesOrderService salesOrderService;
    private final MemberService memberService;
    private final ProductService productService;
    private final PromotionService promotionService;
    private final InventoryService inventoryService;

    public DashboardController(SalesOrderService salesOrderService, MemberService memberService, 
                              ProductService productService, PromotionService promotionService,
                              InventoryService inventoryService) {
        this.salesOrderService = salesOrderService;
        this.memberService = memberService;
        this.productService = productService;
        this.promotionService = promotionService;
        this.inventoryService = inventoryService;
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        BigDecimal todaySales = salesOrderService.getTotalAmountByTimeRange(todayStart, todayEnd);
        int memberCount = memberService.getAll().size();
        int productCount = productService.getAll().size();
        int todayOrders = salesOrderService.getCountByTimeRange(todayStart, todayEnd);
        int activePromotions = 0;
        try {
            activePromotions = promotionService.getActivePromotions().size();
        } catch (Exception e) {
            activePromotions = 0;
        }
        
        summary.put("todaySales", todaySales != null ? todaySales : BigDecimal.ZERO);
        summary.put("memberCount", memberCount);
        summary.put("productCount", productCount);
        summary.put("todayOrders", todayOrders);
        summary.put("activePromotions", activePromotions);
        
        return Result.success(summary);
    }

    @GetMapping("/sales-trend")
    public Result<List<Map<String, Object>>> getSalesTrend(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> trend = salesOrderService.getSalesTrend(days);
        return Result.success(trend);
    }

    @GetMapping("/member-level-distribution")
    public Result<List<Map<String, Object>>> getMemberLevelDistribution() {
        List<Map<String, Object>> distribution = memberService.getLevelDistribution();
        return Result.success(distribution);
    }

    @GetMapping("/category-sales")
    public Result<List<Map<String, Object>>> getCategorySales() {
        LocalDateTime start = LocalDateTime.now().minusDays(30);
        LocalDateTime end = LocalDateTime.now();
        List<Map<String, Object>> sales = salesOrderService.getCategorySales(start, end);
        return Result.success(sales);
    }

    @GetMapping("/latest-orders")
    public Result<List<Map<String, Object>>> getLatestOrders(@RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> orders = salesOrderService.getLatestOrders(limit);
        return Result.success(orders);
    }

    @GetMapping("/top-products")
    public Result<List<Map<String, Object>>> getTopProducts(@RequestParam(defaultValue = "10") int limit) {
        LocalDateTime start = LocalDateTime.now().minusDays(30);
        LocalDateTime end = LocalDateTime.now();
        List<Map<String, Object>> products = salesOrderService.getTopProducts(start, end, limit);
        return Result.success(products);
    }

    @GetMapping("/low-stock-products")
    public Result<List<Map<String, Object>>> getLowStockProducts() {
        List<Map<String, Object>> lowStockProducts = new java.util.ArrayList<>();
        try {
            List<?> lowStock = inventoryService.getLowStock();
            for (Object item : lowStock) {
                if (item instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>) item;
                    lowStockProducts.add(map);
                }
            }
        } catch (Exception e) {
            // 如果服务或查询不存在，返回空列表
        }
        return Result.success(lowStockProducts);
    }

    @GetMapping("/expiring-promotions")
    public Result<List<Map<String, Object>>> getExpiringPromotions() {
        List<Map<String, Object>> expiringPromotions = new java.util.ArrayList<>();
        try {
            LocalDateTime endTime = LocalDateTime.now().plusDays(7);
            List<?> promotions = promotionService.getAll();
            for (Object item : promotions) {
                if (item instanceof com.kebi.supermarket.entity.Promotion) {
                    com.kebi.supermarket.entity.Promotion promotion = (com.kebi.supermarket.entity.Promotion) item;
                    if (promotion.getEndTime() != null && 
                        promotion.getEndTime().isAfter(LocalDateTime.now()) && 
                        promotion.getEndTime().isBefore(endTime)) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", promotion.getId());
                        map.put("name", promotion.getName());
                        map.put("endTime", promotion.getEndTime());
                        map.put("status", promotion.getStatus());
                        expiringPromotions.add(map);
                    }
                }
            }
        } catch (Exception e) {
            // 如果服务或查询不存在，返回空列表
        }
        return Result.success(expiringPromotions);
    }
}