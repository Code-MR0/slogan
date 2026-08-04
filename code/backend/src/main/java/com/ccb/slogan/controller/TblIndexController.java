package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblIndex;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.service.TblIndexService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 表索引 前端控制器
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Api(tags = "表索引")
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TblIndexController {

    private final TblIndexService tblIndexService;
    private final TblDesignMapper tblDesignMapper;

    @ApiOperation("获取表索引列表")
    @GetMapping("/{id}/indexes")
    public Result<List<TblIndex>> listIndexes(@PathVariable Long id) {
        // S1: 校验表存在 + 归属（tbl_design 走租户过滤，查不到即无权访问）
        assertTableExists(id);
        return Result.success(tblIndexService.list(
                new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, id)));
    }

    @ApiOperation("批量保存表索引（先删后插）")
    @PostMapping("/{id}/indexes")
    @Transactional
    public Result<Void> saveIndexes(@PathVariable Long id,
                                    @RequestBody List<TblIndex> indexes) {
        // S1: 校验表存在 + 归属 + 仅草稿/已驳回可编辑
        TblDesign design = assertTableExists(id);
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑索引");
        }
        tblIndexService.remove(new LambdaQueryWrapper<TblIndex>()
                .eq(TblIndex::getTableDesignId, id));
        if (indexes != null) {
            for (TblIndex idx : indexes) {
                idx.setId(null);
                idx.setTableDesignId(id);
                tblIndexService.save(idx);
            }
        }
        return Result.success();
    }

    /** 校验表存在 + 租户归属（tbl_design 走 TenantLineHandler，查不到即无权） */
    private TblDesign assertTableExists(Long id) {
        TblDesign design = tblDesignMapper.selectById(id);
        if (design == null) {
            throw new BusinessException(404, "表设计不存在");
        }
        return design;
    }
}
