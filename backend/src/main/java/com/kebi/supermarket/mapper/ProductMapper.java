package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductMapper {
    Product selectById(Long id);
    Product selectBySku(String sku);
    List<Product> selectAll();
    List<Product> selectByCategoryId(Long categoryId);
    List<Product> selectBySupplierId(Long supplierId);
    int insert(Product product);
    int update(Product product);
    int delete(Long id);
    List<Product> selectActive();
    
    @Select("SELECT COUNT(*) FROM products WHERE status = 'ACTIVE'")
    int count();
    
    @Select("SELECT COUNT(*) FROM inventory iv " +
            "JOIN products p ON iv.product_id = p.id " +
            "WHERE iv.quantity <= iv.min_stock AND iv.quantity > 0")
    int getLowStockCount();
    
    @Select("SELECT COUNT(*) FROM inventory iv " +
            "JOIN products p ON iv.product_id = p.id " +
            "WHERE iv.quantity = 0")
    int getCriticalStockCount();
    
    @Select("SELECT COUNT(*) FROM inventory iv " +
            "JOIN products p ON iv.product_id = p.id " +
            "WHERE iv.quantity > iv.min_stock")
    int getNormalStockCount();
}