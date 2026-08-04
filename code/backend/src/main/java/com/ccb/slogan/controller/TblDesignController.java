package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.dto.FieldRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.dto.TableDesignUpdateRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.service.TblDesignService;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.mapper.StdDataItemMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Api(tags = "表设计")
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TblDesignController {

    private final TblDesignService tblDesignService;
    private final StdDataItemMapper stdDataItemMapper;

    @ApiOperation("表列表")
    @GetMapping
    public Result<?> list(
            @ApiParam("搜索") @RequestParam(required = false) String keyword,
            @ApiParam("状态筛选") @RequestParam(required = false) String status,
            @ApiParam("页码") @RequestParam(required = false) Integer pageNum,
            @ApiParam("每页条数") @RequestParam(required = false) Integer pageSize) {
        return Result.success(tblDesignService.listDesigns(keyword, status, pageNum, pageSize));
    }

    @ApiOperation("表详情（含字段）")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        TblDesign design = tblDesignService.getDesignWithFields(id);
        if (design == null) {
            return Result.error(404, "表设计不存在");
        }
        List<TblField> fields = tblDesignService.getFields(id);
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("design", design);
        result.put("fields", fields);
        return Result.success(result);
    }

    @ApiOperation("创建表设计")
    @PostMapping
    public Result<TblDesign> create(@Valid @RequestBody TableDesignRequest request) {
        return Result.success(tblDesignService.createDesign(request));
    }

    @ApiOperation("更新表基本信息")
    @PutMapping("/{id}")
    public Result<TblDesign> update(@PathVariable Long id, @Valid @RequestBody TableDesignUpdateRequest request) {
        return Result.success(tblDesignService.updateDesign(id, request));
    }

    @ApiOperation("批量添加字段")
    @PostMapping("/{id}/fields")
    public Result<List<TblField>> addFields(@PathVariable Long id,
                                            @Valid @RequestBody List<FieldRequest> fields) {
        return Result.success(tblDesignService.addFields(id, fields));
    }

    @ApiOperation("更新字段")
    @PutMapping("/{id}/fields/{fieldId}")
    public Result<TblField> updateField(@PathVariable Long id,
                                        @PathVariable Long fieldId,
                                        @RequestBody FieldRequest request) {
        return Result.success(tblDesignService.updateField(id, fieldId, request));
    }

    @ApiOperation("删除字段")
    @DeleteMapping("/{id}/fields/{fieldId}")
    public Result<Void> deleteField(@PathVariable Long id, @PathVariable Long fieldId) {
        tblDesignService.deleteField(id, fieldId);
        return Result.success();
    }

    @ApiOperation("移动字段顺序")
    @PutMapping("/{id}/fields/{fieldId}/move")
    public Result<Void> moveField(@PathVariable Long id,
                                  @PathVariable Long fieldId,
                                  @ApiParam("up 或 down") @RequestParam String direction) {
        tblDesignService.moveField(id, fieldId, direction);
        return Result.success();
    }

    @ApiOperation("获取字段列表")
    @GetMapping("/{id}/fields")
    public Result<List<TblField>> getFields(@PathVariable Long id) {
        return Result.success(tblDesignService.getFields(id));
    }

    @ApiOperation("生成 DDL")
    @GetMapping("/{id}/ddl")
    public Result<String> generateDDL(@PathVariable Long id,
                                      @ApiParam("MYSQL 或 ORACLE") @RequestParam(defaultValue = "MYSQL") String dbType) {
        return Result.success(tblDesignService.generateDDL(id, dbType));
    }

    @ApiOperation("提交审核")
    @PostMapping("/{id}/submit-review")
    public Result<TblDesign> submitReview(@PathVariable Long id) {
        return Result.success(tblDesignService.submitForReview(id));
    }

    @ApiOperation("Excel 导出表设计")
    @GetMapping("/{id}/export")
    public void export(@PathVariable Long id, HttpServletResponse response) throws IOException {
        tblDesignService.exportToExcel(id, response);
    }
}