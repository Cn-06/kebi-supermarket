package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.PromotionProduct;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PromotionProductMapper {
    List<PromotionProduct> findByPromotionId(Long promotionId);
    List<PromotionProduct> findByProductId(Long productId);
    int insert(PromotionProduct promotionProduct);
    int deleteByPromotionId(Long promotionId);
    int deleteByProductId(Long productId);
    int delete(Long id);
}