package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Category;
import com.kebi.supermarket.mapper.CategoryMapper;
import com.kebi.supermarket.service.CategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    
    private final CategoryMapper categoryMapper;
    
    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    @Override
    @Cacheable(value = "category", key = "#id")
    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }
    
    @Override
    @Cacheable(value = "category", key = "'name:' + #name")
    public Category getByName(String name) {
        return categoryMapper.selectByName(name);
    }
    
    @Override
    @Cacheable(value = "category", key = "'all'")
    public List<Category> getAll() {
        return categoryMapper.selectAll();
    }
    
    @Override
    @Cacheable(value = "category", key = "'parent:' + #parentId")
    public List<Category> getByParentId(Long parentId) {
        return categoryMapper.selectByParentId(parentId);
    }
    
    @Override
    @Cacheable(value = "category", key = "'active'")
    public List<Category> getActive() {
        return categoryMapper.selectActive();
    }
    
    @Override
    @CacheEvict(value = "category", allEntries = true)
    public Category save(Category category) {
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.update(category);
        }
        return category;
    }
    
    @Override
    @CacheEvict(value = "category", allEntries = true)
    public Category update(Category category) {
        categoryMapper.update(category);
        return categoryMapper.selectById(category.getId());
    }
    
    @Override
    @CacheEvict(value = "category", allEntries = true)
    public void delete(Long id) {
        categoryMapper.delete(id);
    }
}
