package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.Product;
import com.kebi.supermarket.service.ProductService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public Result<Map<String, Object>> getAllProducts(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "sortBy", defaultValue = "default") String sortBy,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Product> allProducts = productService.getAll();
        
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allProducts = allProducts.stream()
                    .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(lowerKeyword)) ||
                                 (p.getSku() != null && p.getSku().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        
        if (categoryId != null && categoryId > 0) {
            allProducts = allProducts.stream()
                    .filter(p -> categoryId.equals(p.getCategoryId()))
                    .collect(Collectors.toList());
        }
        
        allProducts = sortProducts(allProducts, sortBy);
        
        int total = allProducts.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        
        List<Product> pageProducts;
        if (start >= total) {
            pageProducts = new ArrayList<>();
        } else {
            pageProducts = allProducts.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageProducts);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    private List<Product> sortProducts(List<Product> products, String sortBy) {
        switch (sortBy) {
            case "price-asc":
                return products.stream()
                        .sorted((p1, p2) -> Double.compare(
                                p1.getSalePrice() != null ? p1.getSalePrice() : 0,
                                p2.getSalePrice() != null ? p2.getSalePrice() : 0))
                        .collect(Collectors.toList());
            case "price-desc":
                return products.stream()
                        .sorted((p1, p2) -> Double.compare(
                                p2.getSalePrice() != null ? p2.getSalePrice() : 0,
                                p1.getSalePrice() != null ? p1.getSalePrice() : 0))
                        .collect(Collectors.toList());
            case "sales":
                return products.stream()
                        .sorted((p1, p2) -> Integer.compare(
                                p2.getSalesCount() != null ? p2.getSalesCount() : 0,
                                p1.getSalesCount() != null ? p1.getSalesCount() : 0))
                        .collect(Collectors.toList());
            default:
                return products;
        }
    }
    
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable("id") Long id) {
        Product product = productService.getById(id);
        if (product != null) {
            return Result.success(product);
        }
        return Result.error(404, "商品不存在");
    }
    
    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getProductsByCategoryId(@PathVariable("categoryId") Long categoryId) {
        return Result.success(productService.getByCategoryId(categoryId));
    }
    
    @GetMapping("/supplier/{supplierId}")
    public Result<List<Product>> getProductsBySupplierId(@PathVariable("supplierId") Long supplierId) {
        return Result.success(productService.getBySupplierId(supplierId));
    }
    
    @GetMapping("/active")
    public Result<List<Product>> getActiveProducts() {
        return Result.success(productService.getActive());
    }
    
    @PostMapping
    public Result<Product> createProduct(@RequestBody Product product) {
        if (productService.getBySku(product.getSku()) != null) {
            return Result.error(400, "SKU已存在");
        }
        product.setStatus("ACTIVE");
        Product savedProduct = productService.save(product);
        return Result.success("创建成功", savedProduct);
    }
    
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable("id") Long id, @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = productService.update(product);
        return Result.success("更新成功", updatedProduct);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable("id") Long id) {
        productService.delete(id);
        return Result.successWithMessage("删除成功");
    }
}