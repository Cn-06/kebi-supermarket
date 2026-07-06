package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Category;

import java.util.List;

public interface CategoryService {
    Category getById(Long id);
    Category getByName(String name);
    List<Category> getAll();
    List<Category> getByParentId(Long parentId);
    List<Category> getActive();
    Category save(Category category);
    Category update(Category category);
    void delete(Long id);
}