package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.ReviewRecord;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.service.ReviewRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "审核管理")
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewRecordController {

    private final ReviewRecordService reviewRecordService;
    private final TblDesignMapper tblDesignMapper;

    @ApiOperation("待审核列表")
    @GetMapping("/pending")
    public Result<List<Map<String, Object>>> listPending() {
        // 查询所有 PENDING 状态的表
        List<TblDesign> pending = tblDesignMapper.selectList(
                new LambdaQueryWrapper<TblDesign>().eq(TblDesign::getStatus, "PENDING")
                        .orderByDesc(TblDesign::getUpdatedTime));

        java.util.List<Map<String, Object>> list = new java.util.ArrayList<>();
        for (TblDesign d : pending) {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", d.getId());
            item.put("tableCode", d.getTableCode());
            item.put("tableEnName", d.getTableEnName());
            item.put("tableCnName", d.getTableCnName());
            item.put("dbType", d.getDbType());
            item.put("status", d.getStatus());
            item.put("updatedTime", d.getUpdatedTime());
            list.add(item);
        }
        return Result.success(list);
    }

    @ApiOperation("审核通过")
    @PostMapping("/{designId}/approve")
    public Result<ReviewRecord> approve(@PathVariable Long designId,
                                         @RequestParam(required = false) String comment) {
        return Result.success(reviewRecordService.approve(designId, comment));
    }

    @ApiOperation("审核驳回")
    @PostMapping("/{designId}/reject")
    public Result<ReviewRecord> reject(@PathVariable Long designId,
                                        @RequestParam String comment) {
        return Result.success(reviewRecordService.reject(designId, comment));
    }
}
