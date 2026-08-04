package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.TblIndex;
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

    @ApiOperation("获取表索引列表")
    @GetMapping("/{id}/indexes")
    public Result<List<TblIndex>> listIndexes(@PathVariable Long id) {
        return Result.success(tblIndexService.list(
                new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, id)));
    }

    @ApiOperation("批量保存表索引（先删后插）")
    @PostMapping("/{id}/indexes")
    @Transactional
    public Result<Void> saveIndexes(@PathVariable Long id,
                                    @RequestBody List<TblIndex> indexes) {
        tblIndexService.remove(new LambdaQueryWrapper<TblIndex>()
                .eq(TblIndex::getTableDesignId, id));
        for (TblIndex idx : indexes) {
            idx.setId(null);
            idx.setTableDesignId(id);
            tblIndexService.save(idx);
        }
        return Result.success();
    }
}
