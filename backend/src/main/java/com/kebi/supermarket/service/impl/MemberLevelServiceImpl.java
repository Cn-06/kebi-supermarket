package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.MemberLevel;
import com.kebi.supermarket.mapper.MemberLevelMapper;
import com.kebi.supermarket.service.MemberLevelService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MemberLevelServiceImpl implements MemberLevelService {

    private final MemberLevelMapper memberLevelMapper;

    public MemberLevelServiceImpl(MemberLevelMapper memberLevelMapper) {
        this.memberLevelMapper = memberLevelMapper;
    }

    @Override
    public List<MemberLevel> getAll() {
        return memberLevelMapper.findAll();
    }

    @Override
    public MemberLevel getById(Long id) {
        return memberLevelMapper.findById(id);
    }

    @Override
    public MemberLevel getByCode(String code) {
        return memberLevelMapper.findByCode(code);
    }

    @Override
    public MemberLevel getByPoints(Integer points) {
        return memberLevelMapper.findByPoints(points);
    }

    @Override
    public MemberLevel create(MemberLevel memberLevel) {
        memberLevel.setCreatedAt(LocalDateTime.now());
        memberLevel.setUpdatedAt(LocalDateTime.now());
        if (memberLevel.getStatus() == null) {
            memberLevel.setStatus("ACTIVE");
        }
        memberLevelMapper.insert(memberLevel);
        return memberLevel;
    }

    @Override
    public MemberLevel update(Long id, MemberLevel memberLevel) {
        MemberLevel existing = memberLevelMapper.findById(id);
        if (existing != null) {
            existing.setName(memberLevel.getName());
            existing.setCode(memberLevel.getCode());
            existing.setMinPoints(memberLevel.getMinPoints());
            existing.setMaxPoints(memberLevel.getMaxPoints());
            existing.setDiscount(memberLevel.getDiscount());
            existing.setGiftPoints(memberLevel.getGiftPoints());
            existing.setPrivileges(memberLevel.getPrivileges());
            existing.setSortOrder(memberLevel.getSortOrder());
            existing.setStatus(memberLevel.getStatus());
            existing.setUpdatedAt(LocalDateTime.now());
            memberLevelMapper.update(existing);
        }
        return existing;
    }

    @Override
    public void delete(Long id) {
        memberLevelMapper.delete(id);
    }

    @Override
    public List<MemberLevel> getActiveLevels() {
        return memberLevelMapper.findByStatus("ACTIVE");
    }
}