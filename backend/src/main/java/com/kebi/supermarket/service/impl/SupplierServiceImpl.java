package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Supplier;
import com.kebi.supermarket.mapper.SupplierMapper;
import com.kebi.supermarket.service.SupplierService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierServiceImpl implements SupplierService {
    
    private final SupplierMapper supplierMapper;
    
    public SupplierServiceImpl(SupplierMapper supplierMapper) {
        this.supplierMapper = supplierMapper;
    }
    
    @Override
    public Supplier getById(Long id) {
        return supplierMapper.selectById(id);
    }
    
    @Override
    public Supplier getByName(String name) {
        return supplierMapper.selectByName(name);
    }
    
    @Override
    public List<Supplier> getAll() {
        return supplierMapper.selectAll();
    }
    
    @Override
    public List<Supplier> getActive() {
        return supplierMapper.selectActive();
    }
    
    @Override
    public Supplier save(Supplier supplier) {
        if (supplier.getId() == null) {
            supplierMapper.insert(supplier);
        } else {
            supplierMapper.update(supplier);
        }
        return supplier;
    }
    
    @Override
    public Supplier update(Supplier supplier) {
        supplierMapper.update(supplier);
        return supplierMapper.selectById(supplier.getId());
    }
    
    @Override
    public void delete(Long id) {
        supplierMapper.delete(id);
    }
}