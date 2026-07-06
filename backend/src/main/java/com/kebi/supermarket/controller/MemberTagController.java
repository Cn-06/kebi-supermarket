package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.MemberTag;
import com.kebi.supermarket.service.MemberTagService;
import com.kebi.supermarket.util.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/member-tags")
public class MemberTagController {

    private final MemberTagService memberTagService;

    public MemberTagController(MemberTagService memberTagService) {
        this.memberTagService = memberTagService;
    }

    @GetMapping
    public Result<List<MemberTag>> getAll() {
        return Result.success(memberTagService.getAll());
    }

    @GetMapping("/active")
    public Result<List<MemberTag>> getActive() {
        return Result.success(memberTagService.getActiveTags());
    }

    @GetMapping("/{id}")
    public Result<MemberTag> getById(@PathVariable Long id) {
        MemberTag memberTag = memberTagService.getById(id);
        if (memberTag == null) {
            return Result.error(404, "会员标签不存在");
        }
        return Result.success(memberTag);
    }

    @GetMapping("/name/{name}")
    public Result<MemberTag> getByName(@PathVariable String name) {
        MemberTag memberTag = memberTagService.getByName(name);
        if (memberTag == null) {
            return Result.error(404, "会员标签不存在");
        }
        return Result.success(memberTag);
    }

    @PostMapping
    public Result<MemberTag> create(@RequestBody MemberTag memberTag) {
        return Result.success("创建成功", memberTagService.create(memberTag));
    }

    @PutMapping("/{id}")
    public Result<MemberTag> update(@PathVariable Long id, @RequestBody MemberTag memberTag) {
        MemberTag updated = memberTagService.update(id, memberTag);
        if (updated == null) {
            return Result.error(404, "会员标签不存在");
        }
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        memberTagService.delete(id);
        return Result.success("删除成功");
    }
}