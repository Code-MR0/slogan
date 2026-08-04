package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.ApiDesignUpdateRequest;
import com.ccb.slogan.dto.MessageFieldRequest;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.ApiDesignVersion;
import com.ccb.slogan.entity.ApiMessageField;
import com.ccb.slogan.service.ApiDesignService;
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
import java.util.List;
import java.util.Map;

@Api(tags = "接口设计")
@RestController
@RequestMapping("/api/apis")
@RequiredArgsConstructor
public class ApiDesignController {

    private final ApiDesignService apiDesignService;

    // ==================== CRUD ====================

    @ApiOperation("接口列表")
    @GetMapping
    public Result<List<ApiDesign>> list(
            @ApiParam("搜索") @RequestParam(required = false) String keyword,
            @ApiParam("状态筛选") @RequestParam(required = false) String status) {
        return Result.success(apiDesignService.listDesigns(keyword, status));
    }

    @ApiOperation("接口详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        ApiDesign design = apiDesignService.getDesignWithFields(id);
        if (design == null) {
            return Result.error(404, "接口设计不存在");
        }
        List<ApiMessageField> reqFields = apiDesignService.getFields(id, "REQUEST");
        List<ApiMessageField> respFields = apiDesignService.getFields(id, "RESPONSE");

        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("design", design);
        result.put("requestFields", apiDesignService.buildFieldTree(reqFields));
        result.put("responseFields", apiDesignService.buildFieldTree(respFields));
        return Result.success(result);
    }

    @ApiOperation("创建接口设计")
    @PostMapping
    public Result<ApiDesign> create(@Valid @RequestBody ApiDesignRequest request) {
        return Result.success(apiDesignService.createDesign(request));
    }

    @ApiOperation("更新接口基本信息")
    @PutMapping("/{id}")
    public Result<ApiDesign> update(@PathVariable Long id,
                                    @RequestBody ApiDesignUpdateRequest request) {
        return Result.success(apiDesignService.updateDesign(id, request));
    }

    @ApiOperation("删除接口设计")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ApiDesign design = apiDesignService.getById(id);
        if (design == null) {
            return Result.error(404, "接口设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus())) {
            return Result.error(400, "仅草稿状态可删除");
        }
        apiDesignService.removeById(id);
        return Result.success();
    }

    // ==================== 报文管理 ====================

    @ApiOperation("批量添加报文字段")
    @PostMapping("/{id}/fields")
    public Result<List<ApiMessageField>> addFields(@PathVariable Long id,
                                                    @Valid @RequestBody List<MessageFieldRequest> fields) {
        return Result.success(apiDesignService.addFields(id, fields));
    }

    @ApiOperation("更新字段")
    @PutMapping("/{id}/fields/{fieldId}")
    public Result<ApiMessageField> updateField(@PathVariable Long id,
                                                @PathVariable Long fieldId,
                                                @RequestBody MessageFieldRequest request) {
        return Result.success(apiDesignService.updateField(id, fieldId, request));
    }

    @ApiOperation("删除字段")
    @DeleteMapping("/{id}/fields/{fieldId}")
    public Result<Void> deleteField(@PathVariable Long id, @PathVariable Long fieldId) {
        apiDesignService.deleteField(id, fieldId);
        return Result.success();
    }

    @ApiOperation("移动字段")
    @PutMapping("/{id}/fields/{fieldId}/move")
    public Result<Void> moveField(@PathVariable Long id,
                                   @PathVariable Long fieldId,
                                   @ApiParam("up/down/promote/demote") @RequestParam String direction) {
        apiDesignService.moveField(id, fieldId, direction);
        return Result.success();
    }

    @ApiOperation("获取报文树")
    @GetMapping("/{id}/fields")
    public Result<Map<String, Object>> getFields(@PathVariable Long id,
                                                   @ApiParam("REQUEST 或 RESPONSE") @RequestParam(defaultValue = "REQUEST") String messageType) {
        List<ApiMessageField> fields = apiDesignService.getFields(id, messageType);
        return Result.success(new java.util.LinkedHashMap<String, Object>() {{
            put("flat", fields);
            put("tree", apiDesignService.buildFieldTree(fields));
        }});
    }

    // ==================== 审核流程 ====================

    @ApiOperation("提交审核")
    @PostMapping("/{id}/submit")
    public Result<ApiDesign> submitReview(@PathVariable Long id) {
        return Result.success(apiDesignService.submitForReview(id));
    }

    @ApiOperation("审核通过")
    @PostMapping("/{id}/approve")
    public Result<ApiDesign> approveDesign(@PathVariable Long id,
                                            @ApiParam("审核意见") @RequestParam(required = false) String comment) {
        return Result.success(apiDesignService.approveDesign(id, comment));
    }

    @ApiOperation("审核驳回")
    @PostMapping("/{id}/reject")
    public Result<ApiDesign> rejectDesign(@PathVariable Long id,
                                           @ApiParam(value = "驳回理由", required = true) @RequestParam String comment) {
        return Result.success(apiDesignService.rejectDesign(id, comment));
    }

    // ==================== 版本管理 ====================

    @ApiOperation("版本列表")
    @GetMapping("/{id}/versions")
    public Result<List<ApiDesignVersion>> getVersions(@PathVariable Long id) {
        return Result.success(apiDesignService.getVersions(id));
    }

    @ApiOperation("版本详情")
    @GetMapping("/{id}/versions/{versionId}")
    public Result<ApiDesignVersion> getVersionDetail(@PathVariable Long id,
                                                       @PathVariable Long versionId) {
        return Result.success(apiDesignService.getVersionDetail(versionId));
    }

    @ApiOperation("版本对比")
    @GetMapping("/{id}/versions/diff")
    public Result<Map<String, Object>> diffVersions(@PathVariable Long id,
                                                      @RequestParam Long v1,
                                                      @RequestParam Long v2) {
        return Result.success(apiDesignService.diffVersions(id, v1, v2));
    }

    @ApiOperation("版本回滚")
    @PostMapping("/{id}/versions/{versionId}/rollback")
    public Result<ApiDesign> rollback(@PathVariable Long id,
                                       @PathVariable Long versionId) {
        return Result.success(apiDesignService.rollbackToVersion(id, versionId));
    }

    // ==================== 导出 ====================

    @ApiOperation("Excel 导出接口设计")
    @GetMapping("/{id}/export")
    public void export(@PathVariable Long id, HttpServletResponse response) throws IOException {
        ApiDesign design = apiDesignService.getById(id);
        if (design == null) {
            response.sendError(404, "接口设计不存在");
            return;
        }

        String fileName = URLEncoder.encode(design.getServiceEnName() + "_导出.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        exportWithPOI(response, design);
    }

    private void exportWithPOI(HttpServletResponse response, ApiDesign design) throws IOException {
        List<ApiMessageField> reqFields = apiDesignService.getFields(design.getId(), "REQUEST");
        List<ApiMessageField> respFields = apiDesignService.getFields(design.getId(), "RESPONSE");

        org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("联机服务接口");

        // 标题行
        org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("服务基本信息");
        titleRow.createCell(1).setCellValue("服务码: " + (design.getServiceCode() != null ? design.getServiceCode() : ""));
        titleRow.createCell(2).setCellValue("服务名称: " + (design.getServiceCnName() != null ? design.getServiceCnName() : ""));

        // 基本信息行
        String[] basicLabels = {"服务版本", "所属组件", "服务类别", "通讯协议", "服务优先级",
                "服务流量控制", "是否可冲正", "服务可用状态", "服务信息描述"};
        String[] basicValues = {design.getServiceVersion(), design.getComponentCode(),
                design.getServiceCategory(), design.getProtocol(),
                design.getPriority() != null ? String.valueOf(design.getPriority()) : "",
                design.getFlowControl() != null ? String.valueOf(design.getFlowControl()) : "",
                design.getReversible(), design.getAvailable(), design.getDescription()};

        for (int i = 0; i < basicLabels.length; i++) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(1 + i);
            row.createCell(0).setCellValue(basicLabels[i]);
            row.createCell(1).setCellValue(basicValues[i] != null ? basicValues[i] : "");
        }

        // 请求报文表头
        int reqStart = 1 + basicLabels.length + 1;
        org.apache.poi.ss.usermodel.Row reqHeader = sheet.createRow(reqStart);
        reqHeader.createCell(0).setCellValue("请求报文");
        org.apache.poi.ss.usermodel.Row reqCols = sheet.createRow(reqStart + 1);
        String[] fieldHeaders = {"栏位项目名称", "中文名称", "数据项编号", "字段类型", "报文数据类型", "长度", "是否必须"};
        for (int i = 0; i < fieldHeaders.length; i++) {
            reqCols.createCell(i).setCellValue(fieldHeaders[i]);
        }

        // 请求报文字段
        int rowIdx = reqStart + 2;
        for (ApiMessageField f : reqFields) {
            org.apache.poi.ss.usermodel.Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(f.getFieldEnName() != null ? f.getFieldEnName() : "");
            r.createCell(1).setCellValue(f.getFieldCnName() != null ? f.getFieldCnName() : "");
            r.createCell(2).setCellValue(f.getItemCode() != null ? f.getItemCode() : "");
            r.createCell(3).setCellValue(f.getFieldType() != null ? f.getFieldType() : "");
            r.createCell(4).setCellValue(f.getXmlDataType() != null ? f.getXmlDataType() : "");
            r.createCell(5).setCellValue(f.getXmlDataLength() != null ? String.valueOf(f.getXmlDataLength()) : "");
            r.createCell(6).setCellValue("Y".equals(f.getIsRequired()) ? "是" : "否");
        }

        // 响应报文
        int respStart = rowIdx + 1;
        org.apache.poi.ss.usermodel.Row respHeader = sheet.createRow(respStart);
        respHeader.createCell(0).setCellValue("响应报文");
        org.apache.poi.ss.usermodel.Row respCols = sheet.createRow(respStart + 1);
        for (int i = 0; i < fieldHeaders.length; i++) {
            respCols.createCell(i).setCellValue(fieldHeaders[i]);
        }

        rowIdx = respStart + 2;
        for (ApiMessageField f : respFields) {
            org.apache.poi.ss.usermodel.Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(f.getFieldEnName() != null ? f.getFieldEnName() : "");
            r.createCell(1).setCellValue(f.getFieldCnName() != null ? f.getFieldCnName() : "");
            r.createCell(2).setCellValue(f.getItemCode() != null ? f.getItemCode() : "");
            r.createCell(3).setCellValue(f.getFieldType() != null ? f.getFieldType() : "");
            r.createCell(4).setCellValue(f.getXmlDataType() != null ? f.getXmlDataType() : "");
            r.createCell(5).setCellValue(f.getXmlDataLength() != null ? String.valueOf(f.getXmlDataLength()) : "");
            r.createCell(6).setCellValue("Y".equals(f.getIsRequired()) ? "是" : "否");
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
