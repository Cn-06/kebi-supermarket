package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.MemberTag;

import java.util.List;

public interface MemberTagService {
    List<MemberTag> getAll();
    MemberTag getById(Long id);
    MemberTag getByName(String name);
    MemberTag create(MemberTag memberTag);
    MemberTag update(Long id, MemberTag memberTag);
    void delete(Long id);
    List<MemberTag> getActiveTags();
}