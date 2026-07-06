package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Inventory;
import com.kebi.supermarket.exception.InsufficientStockException;
import com.kebi.supermarket.mapper.InventoryMapper;
import com.kebi.supermarket.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {
    
    private final InventoryMapper inventoryMapper;
    
    public InventoryServiceImpl(InventoryMapper inventoryMapper) {
        this.inventoryMapper = inventoryMapper;
    }
    
    @Override
    public Inventory getById(Long id) {
        return inventoryMapper.selectById(id);
    }
    
    @Override
    public Inventory getByProductAndWarehouse(Long productId, Long warehouseId) {
        return inventoryMapper.selectByProductAndWarehouse(productId, warehouseId);
    }
    
    @Override
    public List<Inventory> getAll() {
        return inventoryMapper.selectAll();
    }
    
    @Override
    public List<Inventory> getByProductId(Long productId) {
        return inventoryMapper.selectByProductId(productId);
    }
    
    @Override
    public List<Inventory> getByWarehouseId(Long warehouseId) {
        return inventoryMapper.selectByWarehouseId(warehouseId);
    }
    
    @Override
    public List<Inventory> getLowStock() {
        return inventoryMapper.selectLowStock();
    }
    
    @Override
    public Inventory save(Inventory inventory) {
        if (inventory.getId() == null) {
            inventoryMapper.insert(inventory);
        } else {
            inventoryMapper.update(inventory);
        }
        return inventory;
    }
    
    @Override
    public Inventory update(Inventory inventory) {
        inventoryMapper.update(inventory);
        return inventoryMapper.selectById(inventory.getId());
    }
    
    @Override
    public void delete(Long id) {
        inventoryMapper.delete(id);
    }
    
    @Override
    public void updateQuantity(Long id, Integer quantity) {
        inventoryMapper.updateQuantity(id, quantity);
    }
    
    @Override
    @Transactional
    public void decreaseStock(Long productId, Long warehouseId, Integer quantity) {
        Inventory inventory = getByProductAndWarehouse(productId, warehouseId);
        
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在: productId=" + productId + ", warehouseId=" + warehouseId);
        }
        
        if (inventory.getQuantity() < quantity) {
            throw new InsufficientStockException("库存不足: 当前库存=" + inventory.getQuantity() + ", 需要数量=" + quantity);
        }
        
        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventoryMapper.update(inventory);
    }
    
    @Override
    @Transactional
    public void increaseStock(Long productId, Long warehouseId, Integer quantity) {
        Inventory inventory = getByProductAndWarehouse(productId, warehouseId);
        
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setWarehouseId(warehouseId);
            inventory.setQuantity(quantity);
            inventoryMapper.insert(inventory);
        } else {
            inventory.setQuantity(inventory.getQuantity() + quantity);
            inventoryMapper.update(inventory);
        }
    }
    
    @Override
    public boolean checkStock(Long productId, Long warehouseId, Integer quantity) {
        Inventory inventory = getByProductAndWarehouse(productId, warehouseId);
        
        if (inventory == null) {
            return false;
        }
        
        return inventory.getQuantity() >= quantity;
    }
}