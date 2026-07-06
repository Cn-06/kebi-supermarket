package com.kebi.supermarket.controller;

import com.kebi.supermarket.entity.MemberConsumeRecord;
import com.kebi.supermarket.service.MemberConsumeRecordService;
import com.kebi.supermarket.util.Result;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/member-consume-records")
public class MemberConsumeRecordController {

    private final MemberConsumeRecordService recordService;

    public MemberConsumeRecordController(MemberConsumeRecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public Result<List<MemberConsumeRecord>> getAll() {
        return Result.success(recordService.getAll());
    }

    @GetMapping("/{id}")
    public Result<MemberConsumeRecord> getById(@PathVariable Long id) {
        MemberConsumeRecord record = recordService.getById(id);
        if (record == null) {
            return Result.error(404, "消费记录不存在");
        }
        return Result.success(record);
    }

    @GetMapping("/member/{memberId}")
    public Result<List<MemberConsumeRecord>> getByMemberId(@PathVariable Long memberId) {
        return Result.success(recordService.getByMemberId(memberId));
    }

    @GetMapping("/range")
    public Result<List<MemberConsumeRecord>> getByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(recordService.getByTimeRange(startTime, endTime));
    }

    @GetMapping("/statistics/category")
    public Result<List<Map<String, Object>>> getStatisticsByCategory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(recordService.getStatisticsByCategory(startTime, endTime));
    }

    @GetMapping("/statistics/top-consumers")
    public Result<List<Map<String, Object>>> getTopConsumers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(recordService.getTopConsumers(startTime, endTime));
    }

    @GetMapping("/statistics/total/{memberId}")
    public Result<BigDecimal> getTotalConsume(@PathVariable Long memberId) {
        return Result.success(recordService.getTotalConsume(memberId));
    }

    @GetMapping("/statistics/total-range")
    public Result<BigDecimal> getTotalConsumeByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return Result.success(recordService.getTotalConsumeByTimeRange(startTime, endTime));
    }

    @PostMapping
    public Result<MemberConsumeRecord> create(@RequestBody MemberConsumeRecord record) {
        return Result.success("创建成功", recordService.create(record));
    }

    @PutMapping("/{id}")
    public Result<MemberConsumeRecord> update(@PathVariable Long id, @RequestBody MemberConsumeRecord record) {
        MemberConsumeRecord updated = recordService.update(id, record);
        if (updated == null) {
            return Result.error(404, "消费记录不存在");
        }
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Result.success("删除成功");
    }
}