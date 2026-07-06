package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Inventory;
import com.kebi.supermarket.service.InventoryService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllInventory(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Inventory> allInventory = inventoryService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allInventory = allInventory.stream()
                    .filter(i -> i.getProductId().toString().contains(lowerKeyword) ||
                                 i.getWarehouseId().toString().contains(lowerKeyword))
                    .collect(Collectors.toList());
        }
        
        int total = allInventory.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Inventory> pageInventory;
        if (start >= total) {
            pageInventory = new ArrayList<>();
        } else {
            pageInventory = allInventory.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageInventory);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Inventory> getInventoryById(@PathVariable Long id) {
        Inventory inventory = inventoryService.getById(id);
        if (inventory != null) {
            return Result.success(inventory);
        }
        return Result.error(404, "库存记录不存在");
    }
    
    @GetMapping("/product/{productId}")
    public Result<List<Inventory>> getInventoryByProductId(@PathVariable Long productId) {
        return Result.success(inventoryService.getByProductId(productId));
    }
    
    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<Inventory>> getInventoryByWarehouseId(@PathVariable Long warehouseId) {
        return Result.success(inventoryService.getByWarehouseId(warehouseId));
    }
    
    @GetMapping("/low-stock")
    public Result<List<Inventory>> getLowStockInventory() {
        return Result.success(inventoryService.getLowStock());
    }
    
    @PostMapping
    public Result<Inventory> createInventory(@RequestBody Inventory inventory) {
        Inventory existing = inventoryService.getByProductAndWarehouse(inventory.getProductId(), inventory.getWarehouseId());
        if (existing != null) {
            return Result.error(400, "该商品在该仓库已有库存记录");
        }
        Inventory savedInventory = inventoryService.save(inventory);
        return Result.success("创建成功", savedInventory);
    }
    
    @PutMapping("/{id}")
    public Result<Inventory> updateInventory(@PathVariable Long id, @RequestBody Inventory inventory) {
        inventory.setId(id);
        Inventory updatedInventory = inventoryService.update(inventory);
        return Result.success("更新成功", updatedInventory);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.delete(id);
        return Result.successWithMessage("删除成功");
    }
    
    @PutMapping("/{id}/quantity")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        inventoryService.updateQuantity(id, quantity);
        return Result.successWithMessage("库存数量更新成功");
    }
}