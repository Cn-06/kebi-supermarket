package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.PurchaseOrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PurchaseOrderItemMapper {
    PurchaseOrderItem selectById(Long id);
    List<PurchaseOrderItem> selectByOrderId(Long orderId);
    int insert(PurchaseOrderItem item);
    int update(PurchaseOrderItem item);
    int delete(Long id);
    int deleteByOrderId(Long orderId);
}