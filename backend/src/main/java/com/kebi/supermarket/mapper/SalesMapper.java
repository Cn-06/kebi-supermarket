package com.kebi.supermarket.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 销售数据Mapper
 */
@Mapper
public interface SalesMapper {
    
    /**
     * 获取今日销售额
     */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM sales WHERE DATE(sale_date) = CURDATE()")
    BigDecimal getTodaySales();
    
    /**
     * 获取指定日期的销售额
     */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM sales WHERE DATE(sale_date) = #{date}")
    BigDecimal getSalesByDate(LocalDate date);
    
    /**
     * 获取商品销售排行榜
     */
    @Select("SELECT " +
            "si.product_id, " +
            "p.name as product_name, " +
            "SUM(si.quantity) as total_quantity, " +
            "SUM(si.subtotal) as total_amount " +
            "FROM sales_items si " +
            "JOIN sales s ON si.sale_id = s.id " +
            "JOIN products p ON si.product_id = p.id " +
            "GROUP BY si.product_id, p.name " +
            "ORDER BY total_quantity DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getProductSalesRanking(int limit);
    
    /**
     * 获取分类销售分布
     */
    @Select("SELECT " +
            "c.name as category_name, " +
            "SUM(si.subtotal) as total_amount, " +
            "SUM(si.quantity) as total_quantity " +
            "FROM sales_items si " +
            "JOIN sales s ON si.sale_id = s.id " +
            "JOIN products p ON si.product_id = p.id " +
            "JOIN categories c ON p.category_id = c.id " +
            "GROUP BY c.id, c.name " +
            "ORDER BY total_amount DESC")
    List<Map<String, Object>> getCategorySalesDistribution();
}
