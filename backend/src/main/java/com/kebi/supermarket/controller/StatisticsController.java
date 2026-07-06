package com.kebi.supermarket.controller;

import com.kebi.supermarket.service.StatisticsService;
import com.kebi.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 数据统计控制器 - 增强版仪表盘
 */
@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取仪表盘概览数据
     */
    @GetMapping("/dashboard/overview")
    public Result<Map<String, Object>> getDashboardOverview() {
        try {
            Map<String, Object> overview = statisticsService.getDashboardOverview();
            return Result.success(overview);
        } catch (Exception e) {
            return Result.error("获取仪表盘数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取销售趋势数据（近30天）
     */
    @GetMapping("/sales/trend")
    public Result<List<Map<String, Object>>> getSalesTrend() {
        try {
            List<Map<String, Object>> trend = statisticsService.getSalesTrend();
            return Result.success(trend);
        } catch (Exception e) {
            return Result.error("获取销售趋势失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品销售排行榜
     */
    @GetMapping("/products/ranking")
    public Result<List<Map<String, Object>>> getProductRanking() {
        try {
            List<Map<String, Object>> ranking = statisticsService.getProductSalesRanking();
            return Result.success(ranking);
        } catch (Exception e) {
            return Result.error("获取销售排行榜失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取会员等级分布
     */
    @GetMapping("/members/level-distribution")
    public Result<List<Map<String, Object>>> getMemberLevelDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getMemberLevelDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            return Result.error("获取会员分布失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类销售占比
     */
    @GetMapping("/sales/category-distribution")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getCategorySalesDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            return Result.error("获取分类销售占比失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取周对比数据
     */
    @GetMapping("/sales/weekly-comparison")
    public Result<Map<String, Object>> getWeeklyComparison() {
        try {
            Map<String, Object> comparison = statisticsService.getWeeklyComparison();
            return Result.success(comparison);
        } catch (Exception e) {
            return Result.error("获取周对比数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取库存状态
     */
    @GetMapping("/inventory/status")
    public Result<List<Map<String, Object>>> getInventoryStatus() {
        try {
            List<Map<String, Object>> status = statisticsService.getInventoryStatus();
            return Result.success(status);
        } catch (Exception e) {
            return Result.error("获取库存状态失败: " + e.getMessage());
        }
    }
}
