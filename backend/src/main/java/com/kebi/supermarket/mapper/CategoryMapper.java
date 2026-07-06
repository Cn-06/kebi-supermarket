package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {
    Category selectById(Long id);
    Category selectByName(String name);
    List<Category> selectAll();
    List<Category> selectByParentId(Long parentId);
    int insert(Category category);
    int update(Category category);
    int delete(Long id);
    List<Category> selectActive();
}