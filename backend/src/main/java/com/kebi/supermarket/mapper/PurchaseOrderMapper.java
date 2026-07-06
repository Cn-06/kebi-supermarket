package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.PurchaseOrder;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PurchaseOrderMapper {
    PurchaseOrder selectById(Long id);
    PurchaseOrder selectByOrderNo(String orderNo);
    List<PurchaseOrder> selectAll();
    List<PurchaseOrder> selectByStatus(String status);
    List<PurchaseOrder> selectBySupplierId(Long supplierId);
    int insert(PurchaseOrder purchaseOrder);
    int update(PurchaseOrder purchaseOrder);
    int delete(Long id);
}