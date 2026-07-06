package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.MemberConsumeRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MemberConsumeRecordService {
    List<MemberConsumeRecord> getAll();
    MemberConsumeRecord getById(Long id);
    List<MemberConsumeRecord> getByMemberId(Long memberId);
    List<MemberConsumeRecord> getByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    MemberConsumeRecord create(MemberConsumeRecord record);
    MemberConsumeRecord update(Long id, MemberConsumeRecord record);
    void delete(Long id);
    BigDecimal getTotalConsume(Long memberId);
    BigDecimal getTotalConsumeByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getStatisticsByCategory(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getTopConsumers(LocalDateTime startTime, LocalDateTime endTime);
}