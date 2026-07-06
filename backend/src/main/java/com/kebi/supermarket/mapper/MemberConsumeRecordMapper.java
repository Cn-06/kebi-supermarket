package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.MemberConsumeRecord;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface MemberConsumeRecordMapper {
    List<MemberConsumeRecord> findAll();
    MemberConsumeRecord findById(Long id);
    List<MemberConsumeRecord> findByMemberId(Long memberId);
    List<MemberConsumeRecord> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    int insert(MemberConsumeRecord record);
    int update(MemberConsumeRecord record);
    int delete(Long id);
    BigDecimal sumAmountByMemberId(Long memberId);
    BigDecimal sumAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getConsumeStatisticsByCategory(LocalDateTime startTime, LocalDateTime endTime);
    List<Map<String, Object>> getTopConsumers(LocalDateTime startTime, LocalDateTime endTime);
}