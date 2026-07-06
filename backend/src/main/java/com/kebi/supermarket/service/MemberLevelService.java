package com.kebi.supermarket.service;

import com.kebi.supermarket.entity.MemberLevel;

import java.util.List;

public interface MemberLevelService {
    List<MemberLevel> getAll();
    MemberLevel getById(Long id);
    MemberLevel getByCode(String code);
    MemberLevel getByPoints(Integer points);
    MemberLevel create(MemberLevel memberLevel);
    MemberLevel update(Long id, MemberLevel memberLevel);
    void delete(Long id);
    List<MemberLevel> getActiveLevels();
}