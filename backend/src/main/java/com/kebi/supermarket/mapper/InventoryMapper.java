package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InventoryMapper {
    Inventory selectById(Long id);
    Inventory selectByProductAndWarehouse(Long productId, Long warehouseId);
    List<Inventory> selectAll();
    List<Inventory> selectByProductId(Long productId);
    List<Inventory> selectByWarehouseId(Long warehouseId);
    List<Inventory> selectLowStock();
    int insert(Inventory inventory);
    int update(Inventory inventory);
    int delete(Long id);
    int updateQuantity(Long id, Integer quantity);
}