package com.kebi.supermarket.service;

import com.kebi.supermarket.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据统计服务类 - 增强版仪表盘
 */
@Service
public class StatisticsService {
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private SalesOrderMapper orderMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private SalesMapper salesMapper;
    
    /**
     * 获取仪表盘概览数据
     */
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 今日销售额
        overview.put("todaySales", getTodaySales());
        
        // 今日订单数
        overview.put("todayOrders", getTodayOrderCount());
        
        // 会员总数
        overview.put("totalMembers", getTotalMemberCount());
        
        // 商品总数
        overview.put("totalProducts", getTotalProductCount());
        
        // 库存预警数量
        overview.put("lowStockCount", getLowStockCount());
        
        // 今日新增会员
        overview.put("todayNewMembers", getTodayNewMemberCount());
        
        // 今日访问量（模拟数据）
        overview.put("todayVisits", getTodayVisits());
        
        return overview;
    }
    
    /**
     * 获取销售趋势数据（近30天）
     */
    public List<Map<String, Object>> getSalesTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 29; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(DateTimeFormatter.ISO_LOCAL_DATE));
            dayData.put("dateStr", date.format(DateTimeFormatter.ofPattern("MM-dd")));
            dayData.put("sales", getSalesByDate(date));
            dayData.put("orderCount", getOrderCountByDate(date));
            
            trend.add(dayData);
        }
        
        return trend;
    }
    
    /**
     * 获取销售排行榜（TOP 10商品）
     */
    public List<Map<String, Object>> getProductSalesRanking() {
        List<Map<String, Object>> ranking = new ArrayList<>();
        
        // 获取销售数据
        List<Map<String, Object>> salesData = salesMapper.getProductSalesRanking(10);
        
        for (Map<String, Object> data : salesData) {
            Map<String, Object> item = new HashMap<>();
            item.put("productId", data.get("product_id"));
            item.put("productName", data.get("product_name"));
            item.put("salesQuantity", data.get("total_quantity"));
            item.put("salesAmount", data.get("total_amount"));
            ranking.add(item);
        }
        
        return ranking;
    }
    
    /**
     * 获取会员等级分布
     */
    public List<Map<String, Object>> getMemberLevelDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        // 获取会员等级统计数据
        List<Map<String, Object>> levelData = memberMapper.getMemberLevelDistribution();
        
        for (Map<String, Object> data : levelData) {
            Map<String, Object> item = new HashMap<>();
            item.put("level", data.get("level"));
            item.put("count", data.get("member_count"));
            item.put("percentage", calculatePercentage(
                ((Number) data.get("member_count")).intValue(),
                getTotalMemberCount()
            ));
            distribution.add(item);
        }
        
        return distribution;
    }
    
    /**
     * 获取分类销售占比
     */
    public List<Map<String, Object>> getCategorySalesDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        // 获取分类销售数据
        List<Map<String, Object>> categoryData = salesMapper.getCategorySalesDistribution();
        
        for (Map<String, Object> data : categoryData) {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryName", data.get("category_name"));
            item.put("salesAmount", data.get("total_amount"));
            item.put("salesQuantity", data.get("total_quantity"));
            distribution.add(item);
        }
        
        return distribution;
    }
    
    /**
     * 获取销售对比数据（本周 vs 上周）
     */
    public Map<String, Object> getWeeklyComparison() {
        Map<String, Object> comparison = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate lastWeekStart = weekStart.minusDays(7);
        
        // 本周数据
        Map<String, Object> thisWeek = new HashMap<>();
        thisWeek.put("startDate", weekStart.format(DateTimeFormatter.ISO_LOCAL_DATE));
        thisWeek.put("endDate", today.format(DateTimeFormatter.ISO_LOCAL_DATE));
        thisWeek.put("sales", getSalesBetweenDates(weekStart, today));
        thisWeek.put("orderCount", getOrderCountBetweenDates(weekStart, today));
        
        // 上周数据
        Map<String, Object> lastWeek = new HashMap<>();
        lastWeek.put("startDate", lastWeekStart.format(DateTimeFormatter.ISO_LOCAL_DATE));
        lastWeek.put("endDate", weekStart.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE));
        lastWeek.put("sales", getSalesBetweenDates(lastWeekStart, weekStart.minusDays(1)));
        lastWeek.put("orderCount", getOrderCountBetweenDates(lastWeekStart, weekStart.minusDays(1)));
        
        comparison.put("thisWeek", thisWeek);
        comparison.put("lastWeek", lastWeek);
        comparison.put("growthRate", calculateGrowthRate(
            ((BigDecimal) thisWeek.get("sales")).doubleValue(),
            ((BigDecimal) lastWeek.get("sales")).doubleValue()
        ));
        
        return comparison;
    }
    
    /**
     * 获取库存状态分布
     */
    public List<Map<String, Object>> getInventoryStatus() {
        List<Map<String, Object>> status = new ArrayList<>();
        
        Map<String, Object> normal = new HashMap<>();
        normal.put("status", "正常");
        normal.put("count", getNormalStockCount());
        normal.put("color", "#4caf50");
        
        Map<String, Object> low = new HashMap<>();
        low.put("status", "库存不足");
        low.put("count", getLowStockCount());
        low.put("color", "#ff9800");
        
        Map<String, Object> critical = new HashMap<>();
        critical.put("status", "严重不足");
        critical.put("count", getCriticalStockCount());
        critical.put("color", "#f44336");
        
        status.add(normal);
        status.add(low);
        status.add(critical);
        
        return status;
    }
    
    // 辅助方法
    
    private BigDecimal getTodaySales() {
        try {
            return salesMapper.getTodaySales() != null ? salesMapper.getTodaySales() : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    
    private int getTodayOrderCount() {
        try {
            return orderMapper.getTodayOrderCount();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getTotalMemberCount() {
        try {
            return memberMapper.count();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getTotalProductCount() {
        try {
            return productMapper.count();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getLowStockCount() {
        try {
            return productMapper.getLowStockCount();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getCriticalStockCount() {
        try {
            return productMapper.getCriticalStockCount();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getNormalStockCount() {
        try {
            return productMapper.getNormalStockCount();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getTodayNewMemberCount() {
        try {
            return memberMapper.getTodayNewMemberCount();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int getTodayVisits() {
        // 模拟访问数据
        return (int) (Math.random() * 100) + 50;
    }
    
    private BigDecimal getSalesByDate(LocalDate date) {
        try {
            return salesMapper.getSalesByDate(date) != null ? 
                   salesMapper.getSalesByDate(date) : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    
    private int getOrderCountByDate(LocalDate date) {
        try {
            return orderMapper.getOrderCountByDate(date);
        } catch (Exception e) {
            return 0;
        }
    }
    
    private BigDecimal getSalesBetweenDates(LocalDate start, LocalDate end) {
        BigDecimal total = BigDecimal.ZERO;
        LocalDate current = start;
        
        while (!current.isAfter(end)) {
            total = total.add(getSalesByDate(current));
            current = current.plusDays(1);
        }
        
        return total;
    }
    
    private int getOrderCountBetweenDates(LocalDate start, LocalDate end) {
        int total = 0;
        LocalDate current = start;
        
        while (!current.isAfter(end)) {
            total += getOrderCountByDate(current);
            current = current.plusDays(1);
        }
        
        return total;
    }
    
    private double calculatePercentage(int part, int total) {
        if (total == 0) return 0.0;
        return Math.round((part * 100.0 / total) * 100.0) / 100.0;
    }
    
    private double calculateGrowthRate(double current, double last) {
        if (last == 0) return current > 0 ? 100.0 : 0.0;
        return Math.round(((current - last) / last * 100.0) * 100.0) / 100.0;
    }
}
