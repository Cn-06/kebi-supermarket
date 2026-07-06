package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Promotion;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PromotionMapper {
    List<Promotion> findAll();
    Promotion findById(Long id);
    List<Promotion> findByStatus(String status);
    List<Promotion> findActivePromotions(LocalDateTime now);
    List<Promotion> findByType(String type);
    int insert(Promotion promotion);
    int update(Promotion promotion);
    int delete(Long id);
    int updateStatus(Long id, String status);
}