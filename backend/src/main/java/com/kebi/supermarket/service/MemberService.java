package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.Member;

import java.util.List;
import java.util.Map;

public interface MemberService {
    Member getById(Long id);
    Member getByCardNo(String cardNo);
    Member getByPhone(String phone);
    List<Member> getAll();
    List<Member> getByLevel(String level);
    Member save(Member member);
    Member update(Member member);
    void delete(Long id);
    void updatePoints(Long id, Integer points);
    void updatePassword(Long id, String password);
    
    List<Map<String, Object>> getLevelDistribution();
}