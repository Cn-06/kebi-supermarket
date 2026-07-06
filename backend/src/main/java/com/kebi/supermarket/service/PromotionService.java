package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Promotion;
import com.kebi.supermarket.entity.PromotionProduct;

import java.util.List;

public interface PromotionService {
    List<Promotion> getAll();
    Promotion getById(Long id);
    List<Promotion> getActivePromotions();
    List<Promotion> getByStatus(String status);
    List<Promotion> getByType(String type);
    Promotion create(Promotion promotion);
    Promotion update(Long id, Promotion promotion);
    void delete(Long id);
    void updateStatus(Long id, String status);
    List<PromotionProduct> getProductsByPromotion(Long promotionId);
    void addProductsToPromotion(Long promotionId, List<Long> productIds);
    void removeProductsFromPromotion(Long promotionId, List<Long> productIds);
}