package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Product;

import java.util.List;

public interface ProductService {
    Product getById(Long id);
    Product getBySku(String sku);
    List<Product> getAll();
    List<Product> getByCategoryId(Long categoryId);
    List<Product> getBySupplierId(Long supplierId);
    List<Product> getActive();
    Product save(Product product);
    Product update(Product product);
    void delete(Long id);
}