package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.Member;
import com.kebi.supermarket.mapper.MemberMapper;
import com.kebi.supermarket.service.MemberService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MemberServiceImpl implements MemberService {
    
    private final MemberMapper memberMapper;
    
    public MemberServiceImpl(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }
    
    @Override
    public Member getById(Long id) {
        return memberMapper.selectById(id);
    }
    
    @Override
    public Member getByCardNo(String cardNo) {
        return memberMapper.selectByCardNo(cardNo);
    }
    
    @Override
    public Member getByPhone(String phone) {
        return memberMapper.selectByPhone(phone);
    }
    
    @Override
    public List<Member> getAll() {
        return memberMapper.selectAll();
    }
    
    @Override
    public List<Member> getByLevel(String level) {
        return memberMapper.selectByLevel(level);
    }
    
    @Override
    public Member save(Member member) {
        if (member.getId() == null) {
            memberMapper.insert(member);
        } else {
            memberMapper.update(member);
        }
        return member;
    }
    
    @Override
    public Member update(Member member) {
        memberMapper.update(member);
        return memberMapper.selectById(member.getId());
    }
    
    @Override
    public void delete(Long id) {
        memberMapper.delete(id);
    }
    
    @Override
    public void updatePoints(Long id, Integer points) {
        memberMapper.updatePoints(id, points);
    }
    
    @Override
    public void updatePassword(Long id, String password) {
        memberMapper.updatePassword(id, password);
    }

    @Override
    public List<Map<String, Object>> getLevelDistribution() {
        return memberMapper.getLevelDistribution();
    }
}