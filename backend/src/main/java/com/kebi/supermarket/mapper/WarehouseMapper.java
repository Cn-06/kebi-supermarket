package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Warehouse;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WarehouseMapper {
    Warehouse selectById(Long id);
    Warehouse selectByName(String name);
    List<Warehouse> selectAll();
    int insert(Warehouse warehouse);
    int update(Warehouse warehouse);
    int delete(Long id);
    List<Warehouse> selectActive();
}