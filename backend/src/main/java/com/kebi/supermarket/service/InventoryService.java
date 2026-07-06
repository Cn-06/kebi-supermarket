package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Inventory;

import java.util.List;

public interface InventoryService {
    Inventory getById(Long id);
    Inventory getByProductAndWarehouse(Long productId, Long warehouseId);
    List<Inventory> getAll();
    List<Inventory> getByProductId(Long productId);
    List<Inventory> getByWarehouseId(Long warehouseId);
    List<Inventory> getLowStock();
    Inventory save(Inventory inventory);
    Inventory update(Inventory inventory);
    void delete(Long id);
    void updateQuantity(Long id, Integer quantity);
    
    void decreaseStock(Long productId, Long warehouseId, Integer quantity);
    void increaseStock(Long productId, Long warehouseId, Integer quantity);
    boolean checkStock(Long productId, Long warehouseId, Integer quantity);
}