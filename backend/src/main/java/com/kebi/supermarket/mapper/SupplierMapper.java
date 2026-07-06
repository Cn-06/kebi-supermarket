package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SupplierMapper {
    Supplier selectById(Long id);
    Supplier selectByName(String name);
    List<Supplier> selectAll();
    int insert(Supplier supplier);
    int update(Supplier supplier);
    int delete(Long id);
    List<Supplier> selectActive();
}