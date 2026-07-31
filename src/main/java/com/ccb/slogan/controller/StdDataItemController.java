package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.entity.StdCodeValue;
import com.ccb.slogan.service.StdCodeValueService;
import com.ccb.slogan.service.StdDataItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Api(tags = "标准数据项")
@RestController
@RequestMapping("/api/data-items")
@RequiredArgsConstructor
public class StdDataItemController {

    private final StdDataItemService stdDataItemService;
    private final StdCodeValueService stdCodeValueService;

    @ApiOperation("获取分类树")
    @GetMapping("/category-tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        return Result.success(stdDataItemService.getCategoryTree());
    }

    @ApiOperation("搜索数据项")
    @GetMapping("/search")
    public Result<List<StdDataItem>> search(
            @ApiParam("名称模糊搜索") @RequestParam(required = false) String keyword,
            @ApiParam("编号精确查找") @RequestParam(required = false) String itemCode,
            @ApiParam("信息大类") @RequestParam(required = false) String majorClass,
            @ApiParam("信息小类") @RequestParam(required = false) String minorClass) {
        return Result.success(stdDataItemService.search(keyword, itemCode, majorClass, minorClass));
    }

    @ApiOperation("数据项详情")
    @GetMapping("/{id}")
    public Result<StdDataItem> getById(@PathVariable Long id) {
        return Result.success(stdDataItemService.getById(id));
    }

    @ApiOperation("获取数据项关联的码值")
    @GetMapping("/{id}/code-values")
    public Result<List<StdCodeValue>> getCodeValues(@PathVariable Long id) {
        StdDataItem item = stdDataItemService.getById(id);
        if (item == null || item.getDomainCode() == null || item.getDomainCode().isEmpty()) {
            return Result.success(java.util.Collections.emptyList());
        }
        return Result.success(stdCodeValueService.getByDomainCode(item.getDomainCode()));
    }

    @ApiOperation("Excel 导入标准数据项")
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> importDataItems(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "文件不能为空");
        }
        try {
            Map<String, Object> result = stdDataItemService.importFromExcel(file.getInputStream());
            return Result.success(result);
        } catch (Exception e) {
            log.error("导入数据项失败", e);
            return Result.error(400, "导入失败: " + e.getMessage());
        }
    }
}
