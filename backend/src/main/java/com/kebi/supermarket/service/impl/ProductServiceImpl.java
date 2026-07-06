package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Product;
import com.kebi.supermarket.mapper.ProductMapper;
import com.kebi.supermarket.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    
    private final ProductMapper productMapper;
    
    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }
    
    @Override
    public Product getById(Long id) {
        return productMapper.selectById(id);
    }
    
    @Override
    public Product getBySku(String sku) {
        return productMapper.selectBySku(sku);
    }
    
    @Override
    public List<Product> getAll() {
        return productMapper.selectAll();
    }
    
    @Override
    public List<Product> getByCategoryId(Long categoryId) {
        return productMapper.selectByCategoryId(categoryId);
    }
    
    @Override
    public List<Product> getBySupplierId(Long supplierId) {
        return productMapper.selectBySupplierId(supplierId);
    }
    
    @Override
    public List<Product> getActive() {
        return productMapper.selectActive();
    }
    
    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            productMapper.insert(product);
        } else {
            productMapper.update(product);
        }
        return product;
    }
    
    @Override
    public Product update(Product product) {
        productMapper.update(product);
        return productMapper.selectById(product.getId());
    }
    
    @Override
    public void delete(Long id) {
        productMapper.delete(id);
    }
}