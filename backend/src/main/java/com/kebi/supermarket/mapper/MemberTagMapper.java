package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.MemberTag;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberTagMapper {
    List<MemberTag> findAll();
    MemberTag findById(Long id);
    MemberTag findByName(String name);
    int insert(MemberTag memberTag);
    int update(MemberTag memberTag);
    int delete(Long id);
    List<MemberTag> findByStatus(String status);
    int updateMemberCount(Long tagId, Integer count);
}