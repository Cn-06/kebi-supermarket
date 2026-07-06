package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.MemberLevel;
import com.kebi.supermarket.service.MemberLevelService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/member-levels")
public class MemberLevelController {

    private final MemberLevelService memberLevelService;

    public MemberLevelController(MemberLevelService memberLevelService) {
        this.memberLevelService = memberLevelService;
    }

    @GetMapping
    public Result<List<MemberLevel>> getAll() {
        return Result.success(memberLevelService.getAll());
    }

    @GetMapping("/active")
    public Result<List<MemberLevel>> getActive() {
        return Result.success(memberLevelService.getActiveLevels());
    }

    @GetMapping("/{id}")
    public Result<MemberLevel> getById(@PathVariable Long id) {
        MemberLevel memberLevel = memberLevelService.getById(id);
        if (memberLevel == null) {
            return Result.error(404, "会员等级不存在");
        }
        return Result.success(memberLevel);
    }

    @GetMapping("/code/{code}")
    public Result<MemberLevel> getByCode(@PathVariable String code) {
        MemberLevel memberLevel = memberLevelService.getByCode(code);
        if (memberLevel == null) {
            return Result.error(404, "会员等级不存在");
        }
        return Result.success(memberLevel);
    }

    @GetMapping("/points/{points}")
    public Result<MemberLevel> getByPoints(@PathVariable Integer points) {
        MemberLevel memberLevel = memberLevelService.getByPoints(points);
        if (memberLevel == null) {
            return Result.error(404, "未找到对应的会员等级");
        }
        return Result.success(memberLevel);
    }

    @PostMapping
    public Result<MemberLevel> create(@RequestBody MemberLevel memberLevel) {
        return Result.success("创建成功", memberLevelService.create(memberLevel));
    }

    @PutMapping("/{id}")
    public Result<MemberLevel> update(@PathVariable Long id, @RequestBody MemberLevel memberLevel) {
        MemberLevel updated = memberLevelService.update(id, memberLevel);
        if (updated == null) {
            return Result.error(404, "会员等级不存在");
        }
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        memberLevelService.delete(id);
        return Result.success("删除成功");
    }
}