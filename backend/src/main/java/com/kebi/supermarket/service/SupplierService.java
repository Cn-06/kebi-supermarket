package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Supplier;

import java.util.List;

public interface SupplierService {
    Supplier getById(Long id);
    Supplier getByName(String name);
    List<Supplier> getAll();
    List<Supplier> getActive();
    Supplier save(Supplier supplier);
    Supplier update(Supplier supplier);
    void delete(Long id);
}