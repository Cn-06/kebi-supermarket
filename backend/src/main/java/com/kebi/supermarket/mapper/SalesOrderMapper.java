package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface SalesOrderMapper {
    SalesOrder selectById(Long id);
    SalesOrder selectByOrderNo(String orderNo);
    List<SalesOrder> selectAll();
    List<SalesOrder> selectByStatus(String status);
    List<SalesOrder> selectByMemberId(Long memberId);
    int insert(SalesOrder salesOrder);
    int update(SalesOrder salesOrder);
    int delete(Long id);
    
    BigDecimal sumAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    Integer countByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getSalesTrend(int days);
    List<Map<String, Object>> getCategorySales(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getLatestOrders(int limit);
    List<Map<String, Object>> getTopProducts(LocalDateTime startTime, LocalDateTime endTime, int limit);
    
    @Select("SELECT COUNT(*) FROM sales_orders WHERE DATE(created_at) = CURDATE()")
    int getTodayOrderCount();
    
    @Select("SELECT COUNT(*) FROM sales_orders WHERE DATE(created_at) = #{date}")
    int getOrderCountByDate(LocalDate date);
}