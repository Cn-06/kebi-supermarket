package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Category;
import com.kebi.supermarket.service.CategoryService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllCategories(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Category> allCategories = categoryService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allCategories = allCategories.stream()
                    .filter(c -> (c.getName() != null && c.getName().toLowerCase().contains(lowerKeyword)) ||
                                 (c.getDescription() != null && c.getDescription().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        int total = allCategories.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Category> pageCategories;
        if (start >= total) {
            pageCategories = new ArrayList<>();
        } else {
            pageCategories = allCategories.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageCategories);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category != null) {
            return Result.success(category);
        }
        return Result.error(404, "分类不存在");
    }
    
    @GetMapping("/parent/{parentId}")
    public Result<List<Category>> getCategoriesByParentId(@PathVariable Long parentId) {
        return Result.success(categoryService.getByParentId(parentId));
    }
    
    @GetMapping("/active")
    public Result<List<Category>> getActiveCategories() {
        return Result.success(categoryService.getActive());
    }
    
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        if (categoryService.getByName(category.getName()) != null) {
            return Result.error(400, "分类名称已存在");
        }
        category.setStatus("ACTIVE");
        Category savedCategory = categoryService.save(category);
        return Result.success("创建成功", savedCategory);
    }
    
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        Category updatedCategory = categoryService.update(category);
        return Result.success("更新成功", updatedCategory);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.successWithMessage("删除成功");
    }
}