package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.SalesOrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SalesOrderItemMapper {
    SalesOrderItem selectById(Long id);
    List<SalesOrderItem> selectByOrderId(Long orderId);
    int insert(SalesOrderItem item);
    int update(SalesOrderItem item);
    int delete(Long id);
    int deleteByOrderId(Long orderId);
}