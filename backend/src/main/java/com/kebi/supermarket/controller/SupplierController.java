package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Supplier;
import com.kebi.supermarket.service.SupplierService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
    
    private final SupplierService supplierService;
    
    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllSuppliers(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Supplier> allSuppliers = supplierService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allSuppliers = allSuppliers.stream()
                    .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lowerKeyword)) ||
                                 (s.getContactName() != null && s.getContactName().toLowerCase().contains(lowerKeyword)) ||
                                 (s.getPhone() != null && s.getPhone().contains(keyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allSuppliers.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Supplier> pageSuppliers;
        if (start >= total) {
            pageSuppliers = new ArrayList<>();
        } else {
            pageSuppliers = allSuppliers.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageSuppliers);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierService.getById(id);
        if (supplier != null) {
            return Result.success(supplier);
        }
        return Result.error(404, "供应商不存在");
    }
    
    @GetMapping("/active")
    public Result<List<Supplier>> getActiveSuppliers() {
        return Result.success(supplierService.getActive());
    }
    
    @PostMapping
    public Result<Supplier> createSupplier(@RequestBody Supplier supplier) {
        if (supplierService.getByName(supplier.getName()) != null) {
            return Result.error(400, "供应商名称已存在");
        }
        supplier.setStatus("ACTIVE");
        Supplier savedSupplier = supplierService.save(supplier);
        return Result.success("创建成功", savedSupplier);
    }
    
    @PutMapping("/{id}")
    public Result<Supplier> updateSupplier(@PathVariable Long id, @RequestBody Supplier supplier) {
        supplier.setId(id);
        Supplier updatedSupplier = supplierService.update(supplier);
        return Result.success("更新成功", updatedSupplier);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.delete(id);
        return Result.successWithMessage("删除成功");
    }
}