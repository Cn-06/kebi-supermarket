package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.MemberConsumeRecord;
import com.kebi.supermarket.mapper.MemberConsumeRecordMapper;
import com.kebi.supermarket.service.MemberConsumeRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class MemberConsumeRecordServiceImpl implements MemberConsumeRecordService {

    private final MemberConsumeRecordMapper recordMapper;

    public MemberConsumeRecordServiceImpl(MemberConsumeRecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    @Override
    public List<MemberConsumeRecord> getAll() {
        return recordMapper.findAll();
    }

    @Override
    public MemberConsumeRecord getById(Long id) {
        return recordMapper.findById(id);
    }

    @Override
    public List<MemberConsumeRecord> getByMemberId(Long memberId) {
        return recordMapper.findByMemberId(memberId);
    }

    @Override
    public List<MemberConsumeRecord> getByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return recordMapper.findByTimeRange(startTime, endTime);
    }

    @Override
    public MemberConsumeRecord create(MemberConsumeRecord record) {
        record.setCreatedAt(LocalDateTime.now());
        if (record.getConsumeTime() == null) {
            record.setConsumeTime(LocalDateTime.now());
        }
        recordMapper.insert(record);
        return record;
    }

    @Override
    public MemberConsumeRecord update(Long id, MemberConsumeRecord record) {
        MemberConsumeRecord existing = recordMapper.findById(id);
        if (existing != null) {
            existing.setAmount(record.getAmount());
            existing.setPointsEarned(record.getPointsEarned());
            existing.setPointsUsed(record.getPointsUsed());
            existing.setActualPay(record.getActualPay());
            existing.setPaymentMethod(record.getPaymentMethod());
            existing.setGoodsCategory(record.getGoodsCategory());
            existing.setTags(record.getTags());
            recordMapper.update(existing);
        }
        return existing;
    }

    @Override
    public void delete(Long id) {
        recordMapper.delete(id);
    }

    @Override
    public BigDecimal getTotalConsume(Long memberId) {
        BigDecimal total = recordMapper.sumAmountByMemberId(memberId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getTotalConsumeByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        BigDecimal total = recordMapper.sumAmountByTimeRange(startTime, endTime);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    public List<Map<String, Object>> getStatisticsByCategory(LocalDateTime startTime, LocalDateTime endTime) {
        return recordMapper.getConsumeStatisticsByCategory(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getTopConsumers(LocalDateTime startTime, LocalDateTime endTime) {
        return recordMapper.getTopConsumers(startTime, endTime);
    }
}