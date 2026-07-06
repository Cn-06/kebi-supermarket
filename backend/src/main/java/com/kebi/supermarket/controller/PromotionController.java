package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Promotion;
import com.kebi.supermarket.entity.PromotionProduct;
import com.kebi.supermarket.service.PromotionService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public Result<Map<String, Object>> getAll(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "status", required = false) String status) {
        List<Promotion> allPromotions = promotionService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allPromotions = allPromotions.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(lowerKeyword))
                    .collect(Collectors.toList());
        }
        
        if (status != null && !status.isEmpty()) {
            allPromotions = allPromotions.stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .collect(Collectors.toList());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", allPromotions);
        
        return Result.success(result);
    }

    @GetMapping("/active")
    public Result<List<Promotion>> getActive() {
        return Result.success(promotionService.getActivePromotions());
    }

    @GetMapping("/{id}")
    public Result<Promotion> getById(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        if (promotion == null) {
            return Result.error(404, "促销活动不存在");
        }
        return Result.success(promotion);
    }

    @GetMapping("/status/{status}")
    public Result<List<Promotion>> getByStatus(@PathVariable String status) {
        return Result.success(promotionService.getByStatus(status));
    }

    @GetMapping("/type/{type}")
    public Result<List<Promotion>> getByType(@PathVariable String type) {
        return Result.success(promotionService.getByType(type));
    }

    @GetMapping("/{id}/products")
    public Result<List<PromotionProduct>> getProducts(@PathVariable Long id) {
        return Result.success(promotionService.getProductsByPromotion(id));
    }

    @PostMapping
    public Result<Promotion> create(@RequestBody Promotion promotion) {
        return Result.success("创建成功", promotionService.create(promotion));
    }

    @PutMapping("/{id}")
    public Result<Promotion> update(@PathVariable Long id, @RequestBody Promotion promotion) {
        Promotion updated = promotionService.update(id, promotion);
        if (updated == null) {
            return Result.error(404, "促销活动不存在");
        }
        return Result.success("更新成功", updated);
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam String status) {
        promotionService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/products")
    public Result<String> addProducts(@PathVariable Long id, @RequestBody Map<String, List<Long>> request) {
        List<Long> productIds = request.get("productIds");
        promotionService.addProductsToPromotion(id, productIds);
        return Result.success("商品添加成功");
    }

    @DeleteMapping("/{id}/products")
    public Result<String> removeProducts(@PathVariable Long id, @RequestBody Map<String, List<Long>> request) {
        List<Long> productIds = request.get("productIds");
        promotionService.removeProductsFromPromotion(id, productIds);
        return Result.success("商品移除成功");
    }
}