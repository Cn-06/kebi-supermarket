package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Warehouse;
import com.kebi.supermarket.mapper.WarehouseMapper;
import com.kebi.supermarket.service.WarehouseService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseServiceImpl implements WarehouseService {
    
    private final WarehouseMapper warehouseMapper;
    
    public WarehouseServiceImpl(WarehouseMapper warehouseMapper) {
        this.warehouseMapper = warehouseMapper;
    }
    
    @Override
    public Warehouse getById(Long id) {
        return warehouseMapper.selectById(id);
    }
    
    @Override
    public Warehouse getByName(String name) {
        return warehouseMapper.selectByName(name);
    }
    
    @Override
    public List<Warehouse> getAll() {
        return warehouseMapper.selectAll();
    }
    
    @Override
    public List<Warehouse> getActive() {
        return warehouseMapper.selectActive();
    }
    
    @Override
    public Warehouse save(Warehouse warehouse) {
        if (warehouse.getId() == null) {
            warehouseMapper.insert(warehouse);
        } else {
            warehouseMapper.update(warehouse);
        }
        return warehouse;
    }
    
    @Override
    public Warehouse update(Warehouse warehouse) {
        warehouseMapper.update(warehouse);
        return warehouseMapper.selectById(warehouse.getId());
    }
    
    @Override
    public void delete(Long id) {
        warehouseMapper.delete(id);
    }
}