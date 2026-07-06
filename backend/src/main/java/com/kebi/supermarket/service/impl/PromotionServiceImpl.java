package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Promotion;
import com.kebi.supermarket.entity.PromotionProduct;
import com.kebi.supermarket.mapper.PromotionMapper;
import com.kebi.supermarket.mapper.PromotionProductMapper;
import com.kebi.supermarket.service.PromotionService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionMapper promotionMapper;
    private final PromotionProductMapper promotionProductMapper;

    public PromotionServiceImpl(PromotionMapper promotionMapper, PromotionProductMapper promotionProductMapper) {
        this.promotionMapper = promotionMapper;
        this.promotionProductMapper = promotionProductMapper;
    }

    @Override
    @Cacheable(value = "promotion", key = "'all'")
    public List<Promotion> getAll() {
        return promotionMapper.findAll();
    }

    @Override
    @Cacheable(value = "promotion", key = "#id")
    public Promotion getById(Long id) {
        return promotionMapper.findById(id);
    }

    @Override
    @Cacheable(value = "promotion", key = "'active'")
    public List<Promotion> getActivePromotions() {
        return promotionMapper.findActivePromotions(LocalDateTime.now());
    }

    @Override
    @Cacheable(value = "promotion", key = "'status:' + #status")
    public List<Promotion> getByStatus(String status) {
        return promotionMapper.findByStatus(status);
    }

    @Override
    @Cacheable(value = "promotion", key = "'type:' + #type")
    public List<Promotion> getByType(String type) {
        return promotionMapper.findByType(type);
    }

    @Override
    @CacheEvict(value = "promotion", allEntries = true)
    public Promotion create(Promotion promotion) {
        promotion.setCreatedAt(LocalDateTime.now());
        promotion.setUpdatedAt(LocalDateTime.now());
        if (promotion.getStatus() == null) {
            promotion.setStatus("ACTIVE");
        }
        promotionMapper.insert(promotion);
        return promotion;
    }

    @Override
    @CacheEvict(value = "promotion", allEntries = true)
    public Promotion update(Long id, Promotion promotion) {
        Promotion existing = promotionMapper.findById(id);
        if (existing != null) {
            existing.setName(promotion.getName());
            existing.setType(promotion.getType());
            existing.setDiscountValue(promotion.getDiscountValue());
            existing.setMinAmount(promotion.getMinAmount());
            existing.setGiftProductId(promotion.getGiftProductId());
            existing.setGiftQuantity(promotion.getGiftQuantity());
            existing.setPointMultiplier(promotion.getPointMultiplier());
            existing.setStartTime(promotion.getStartTime());
            existing.setEndTime(promotion.getEndTime());
            existing.setStatus(promotion.getStatus());
            existing.setRemark(promotion.getRemark());
            existing.setUpdatedAt(LocalDateTime.now());
            promotionMapper.update(existing);
        }
        return existing;
    }

    @Override
    @Transactional
    @CacheEvict(value = "promotion", allEntries = true)
    public void delete(Long id) {
        promotionProductMapper.deleteByPromotionId(id);
        promotionMapper.delete(id);
    }

    @Override
    @CacheEvict(value = "promotion", allEntries = true)
    public void updateStatus(Long id, String status) {
        promotionMapper.updateStatus(id, status);
    }

    @Override
    public List<PromotionProduct> getProductsByPromotion(Long promotionId) {
        return promotionProductMapper.findByPromotionId(promotionId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "promotion", allEntries = true)
    public void addProductsToPromotion(Long promotionId, List<Long> productIds) {
        for (Long productId : productIds) {
            PromotionProduct pp = new PromotionProduct();
            pp.setPromotionId(promotionId);
            pp.setProductId(productId);
            promotionProductMapper.insert(pp);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "promotion", allEntries = true)
    public void removeProductsFromPromotion(Long promotionId, List<Long> productIds) {
        List<PromotionProduct> existing = promotionProductMapper.findByPromotionId(promotionId);
        for (PromotionProduct pp : existing) {
            if (productIds.contains(pp.getProductId())) {
                promotionProductMapper.delete(pp.getId());
            }
        }
    }
}
