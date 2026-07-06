package com.kebi.supermarket.mapper;

import com.kebi.supermarket.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MemberMapper {
    Member selectById(Long id);
    Member selectByCardNo(String cardNo);
    Member selectByPhone(String phone);
    List<Member> selectAll();
    List<Member> selectByLevel(String level);
    int insert(Member member);
    int update(Member member);
    int delete(Long id);
    int updatePoints(Long id, Integer points);
    int updatePassword(Long id, String password);
    
    List<Map<String, Object>> getLevelDistribution();
    
    @Select("SELECT COUNT(*) FROM members WHERE status = 'ACTIVE'")
    int count();
    
    @Select("SELECT level, COUNT(*) as member_count " +
            "FROM members " +
            "WHERE status = 'ACTIVE' " +
            "GROUP BY level")
    List<Map<String, Object>> getMemberLevelDistribution();
    
    @Select("SELECT COUNT(*) FROM members " +
            "WHERE status = 'ACTIVE' " +
            "AND DATE(created_at) = CURDATE()")
    int getTodayNewMemberCount();
}