package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.TblDesignVersion;
import com.ccb.slogan.service.TblDesignVersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "版本管理")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TblDesignVersionController {

    private final TblDesignVersionService versionService;

    @ApiOperation("表版本列表")
    @GetMapping("/tables/{id}/versions")
    public Result<List<TblDesignVersion>> listVersions(@PathVariable Long id) {
        return Result.success(versionService.listByDesignId(id));
    }

    @ApiOperation("表版本详情")
    @GetMapping("/tables/{id}/versions/{versionId}")
    public Result<TblDesignVersion> getVersion(@PathVariable Long id, @PathVariable Long versionId) {
        return Result.success(versionService.getById(versionId));
    }

    @ApiOperation("表版本 Diff")
    @GetMapping("/tables/{id}/versions/diff")
    public Result<Map<String, Object>> diffVersions(@PathVariable Long id,
                                                     @RequestParam Long v1,
                                                     @RequestParam Long v2) {
        return Result.success(versionService.diffVersions(v1, v2));
    }

    @ApiOperation("表回滚到指定版本")
    @PostMapping("/tables/{id}/rollback")
    public Result<TblDesignVersion> rollback(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long versionId = body.get("versionId");
        return Result.success(versionService.rollbackToVersion(id, versionId));
    }
}
