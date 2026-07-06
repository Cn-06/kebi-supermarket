package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Warehouse;
import com.kebi.supermarket.service.WarehouseService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {
    
    private final WarehouseService warehouseService;
    
    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllWarehouses(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Warehouse> allWarehouses = warehouseService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allWarehouses = allWarehouses.stream()
                    .filter(w -> (w.getName() != null && w.getName().toLowerCase().contains(lowerKeyword)) ||
                                 (w.getAddress() != null && w.getAddress().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allWarehouses.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Warehouse> pageWarehouses;
        if (start >= total) {
            pageWarehouses = new ArrayList<>();
        } else {
            pageWarehouses = allWarehouses.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageWarehouses);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Warehouse> getWarehouseById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.getById(id);
        if (warehouse != null) {
            return Result.success(warehouse);
        }
        return Result.error(404, "仓库不存在");
    }
    
    @GetMapping("/active")
    public Result<List<Warehouse>> getActiveWarehouses() {
        return Result.success(warehouseService.getActive());
    }
    
    @PostMapping
    public Result<Warehouse> createWarehouse(@RequestBody Warehouse warehouse) {
        if (warehouseService.getByName(warehouse.getName()) != null) {
            return Result.error(400, "仓库名称已存在");
        }
        warehouse.setStatus("ACTIVE");
        Warehouse savedWarehouse = warehouseService.save(warehouse);
        return Result.success("创建成功", savedWarehouse);
    }
    
    @PutMapping("/{id}")
    public Result<Warehouse> updateWarehouse(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        warehouse.setId(id);
        Warehouse updatedWarehouse = warehouseService.update(warehouse);
        return Result.success("更新成功", updatedWarehouse);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteWarehouse(@PathVariable Long id) {
        warehouseService.delete(id);
        return Result.successWithMessage("删除成功");
    }
}