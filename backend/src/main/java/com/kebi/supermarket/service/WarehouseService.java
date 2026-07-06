package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Warehouse;

import java.util.List;

public interface WarehouseService {
    Warehouse getById(Long id);
    Warehouse getByName(String name);
    List<Warehouse> getAll();
    List<Warehouse> getActive();
    Warehouse save(Warehouse warehouse);
    Warehouse update(Warehouse warehouse);
    void delete(Long id);
}