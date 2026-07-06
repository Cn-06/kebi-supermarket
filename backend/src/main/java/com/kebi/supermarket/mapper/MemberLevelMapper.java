package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.MemberLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberLevelMapper {
    List<MemberLevel> findAll();
    MemberLevel findById(Long id);
    MemberLevel findByCode(String code);
    MemberLevel findByPoints(Integer points);
    int insert(MemberLevel memberLevel);
    int update(MemberLevel memberLevel);
    int delete(Long id);
    List<MemberLevel> findByStatus(String status);
}