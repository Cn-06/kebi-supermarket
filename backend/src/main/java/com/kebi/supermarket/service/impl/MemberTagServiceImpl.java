package com.kebi.supermarket.service.impl;

import com.kebi.supermarket.entity.MemberTag;
import com.kebi.supermarket.mapper.MemberTagMapper;
import com.kebi.supermarket.service.MemberTagService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MemberTagServiceImpl implements MemberTagService {

    private final MemberTagMapper memberTagMapper;

    public MemberTagServiceImpl(MemberTagMapper memberTagMapper) {
        this.memberTagMapper = memberTagMapper;
    }

    @Override
    public List<MemberTag> getAll() {
        return memberTagMapper.findAll();
    }

    @Override
    public MemberTag getById(Long id) {
        return memberTagMapper.findById(id);
    }

    @Override
    public MemberTag getByName(String name) {
        return memberTagMapper.findByName(name);
    }

    @Override
    public MemberTag create(MemberTag memberTag) {
        memberTag.setCreatedAt(LocalDateTime.now());
        memberTag.setUpdatedAt(LocalDateTime.now());
        if (memberTag.getStatus() == null) {
            memberTag.setStatus("ACTIVE");
        }
        if (memberTag.getMemberCount() == null) {
            memberTag.setMemberCount(0);
        }
        memberTagMapper.insert(memberTag);
        return memberTag;
    }

    @Override
    public MemberTag update(Long id, MemberTag memberTag) {
        MemberTag existing = memberTagMapper.findById(id);
        if (existing != null) {
            existing.setName(memberTag.getName());
            existing.setColor(memberTag.getColor());
            existing.setDescription(memberTag.getDescription());
            existing.setStatus(memberTag.getStatus());
            existing.setUpdatedAt(LocalDateTime.now());
            memberTagMapper.update(existing);
        }
        return existing;
    }

    @Override
    public void delete(Long id) {
        memberTagMapper.delete(id);
    }

    @Override
    public List<MemberTag> getActiveTags() {
        return memberTagMapper.findByStatus("ACTIVE");
    }
}