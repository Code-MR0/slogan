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
    public Result<List<TblDesign>> list(
            @ApiParam("搜索") @RequestParam(required = false) String keyword,
            @ApiParam("状态筛选") @RequestParam(required = false) String status) {
        return Result.success(tblDesignService.listDesigns(keyword, status));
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
        TblDesign design = tblDesignService.getById(id);
        if (design == null) {
            response.sendError(404, "表设计不存在");
            return;
        }
        List<TblField> fields = tblDesignService.getFields(id);

        String batchNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = URLEncoder.encode(design.getTableEnName() + "_导出.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        // 使用 EasyExcel 写入
        com.alibaba.excel.EasyExcel.write(response.getOutputStream())
                .sheet("库结构")
                .head(sheet1Head())
                .doWrite(sheet1Data(design, batchNo));

        // 第二个 Sheet 需要重新创建 writer，用 .needHead(false) 避免报错
        // 这里简化处理：分别写两个 workbook？EasyExcel 不直接支持多 sheet 动态写入...
        // 使用标准 POI 方式
        exportWithPOI(response, design, fields);
    }

    private void exportWithPOI(HttpServletResponse response, TblDesign design, List<TblField> fields) throws IOException {
        String batchNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();

        // Sheet 1: 库结构
        org.apache.poi.ss.usermodel.Sheet sheet1 = workbook.createSheet("库结构");
        List<List<String>> head1 = sheet1Head();
        List<List<String>> data1 = sheet1Data(design, batchNo);

        int rowIdx = 0;
        // 写表头
        org.apache.poi.ss.usermodel.Row headerRow1 = sheet1.createRow(rowIdx++);
        for (int i = 0; i < head1.size(); i++) {
            headerRow1.createCell(i).setCellValue(head1.get(i).get(0));
        }
        // 写数据
        for (List<String> row : data1) {
            org.apache.poi.ss.usermodel.Row r = sheet1.createRow(rowIdx++);
            for (int i = 0; i < row.size(); i++) {
                r.createCell(i).setCellValue(row.get(i) != null ? row.get(i) : "");
            }
        }

        // Sheet 2: 表结构
        org.apache.poi.ss.usermodel.Sheet sheet2 = workbook.createSheet("表结构");
        List<List<String>> head2 = sheet2Head();
        List<List<String>> data2 = sheet2Data(design, fields, batchNo);

        rowIdx = 0;
        org.apache.poi.ss.usermodel.Row headerRow2 = sheet2.createRow(rowIdx++);
        for (int i = 0; i < head2.size(); i++) {
            headerRow2.createCell(i).setCellValue(head2.get(i).get(0));
        }
        for (List<String> row : data2) {
            org.apache.poi.ss.usermodel.Row r = sheet2.createRow(rowIdx++);
            for (int i = 0; i < row.size(); i++) {
                r.createCell(i).setCellValue(row.get(i) != null ? row.get(i) : "");
            }
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private List<List<String>> sheet1Head() {
        return Arrays.asList(
                Arrays.asList("管理批次"), Arrays.asList("逻辑子系统"), Arrays.asList("逻辑子系统英文简称"),
                Arrays.asList("物理子系统"), Arrays.asList("物理子系统英文简称"), Arrays.asList("库表编号"),
                Arrays.asList("模式名"), Arrays.asList("表英文名"), Arrays.asList("表中文名"),
                Arrays.asList("是否入湖"), Arrays.asList("是否数据副本"), Arrays.asList("是否数据主本"),
                Arrays.asList("元数据集群名"), Arrays.asList("数据分类"), Arrays.asList("数据库类型"),
                Arrays.asList("申请原因"), Arrays.asList("申请人账号"), Arrays.asList("申请人联系电话"),
                Arrays.asList("申请人姓名"), Arrays.asList("数据状态"), Arrays.asList("备注")
        );
    }

    private List<List<String>> sheet1Data(TblDesign design, String batchNo) {
        List<String> row = new ArrayList<>();
        row.add(batchNo);                              // 管理批次
        row.add(design.getSystemId());                  // 逻辑子系统
        row.add("");                                    // 逻辑子系统英文简称
        row.add(design.getSystemId());                  // 物理子系统
        row.add("");                                    // 物理子系统英文简称
        row.add(design.getTableCode());                // 库表编号
        row.add(design.getSchemaName());               // 模式名
        row.add(design.getTableEnName());              // 表英文名
        row.add(design.getTableCnName());              // 表中文名
        row.add("是");                                  // 是否入湖
        row.add("否");                                  // 是否数据副本
        row.add("是");                                  // 是否数据主本
        row.add("");                                    // 元数据集群名
        row.add("业务结果数据");                         // 数据分类
        row.add(design.getDbType());                   // 数据库类型
        row.add("数据库表存储策略批量回补");              // 申请原因
        row.add("");                                    // 申请人账号
        row.add("");                                    // 申请人联系电话
        row.add("");                                    // 申请人姓名
        row.add("PUBLISHED".equals(design.getStatus()) ? "有效" : "无效");  // 数据状态
        row.add("");                                    // 备注
        return Arrays.asList(row);
    }

    private List<List<String>> sheet2Head() {
        return Arrays.asList(
                Arrays.asList("管理批次"), Arrays.asList("逻辑子系统"), Arrays.asList("逻辑子系统英文简称"),
                Arrays.asList("物理子系统"), Arrays.asList("物理子系统英文简称"), Arrays.asList("库表编号"),
                Arrays.asList("模式名"), Arrays.asList("表英文名"), Arrays.asList("表中文名"),
                Arrays.asList("元数据集群名"), Arrays.asList("数据项编号"), Arrays.asList("字段英文名"),
                Arrays.asList("字段中文名"), Arrays.asList("域中文名称"), Arrays.asList("取值范围"),
                Arrays.asList("数据格式"), Arrays.asList("是否为主键"), Arrays.asList("是否为空"),
                Arrays.asList("是否为数据生成时间"), Arrays.asList("是否敏感信息"), Arrays.asList("敏感信息种类"),
                Arrays.asList("缺省值"), Arrays.asList("是否有业务数据录入"), Arrays.asList("是否需P9初始化"),
                Arrays.asList("是否表业务日期"), Arrays.asList("是否来源D模型"), Arrays.asList("申请原因"),
                Arrays.asList("安全分级")
        );
    }

    private List<List<String>> sheet2Data(TblDesign design, List<TblField> fields, String batchNo) {
        List<List<String>> data = new ArrayList<>();
        for (TblField f : fields) {
            List<String> row = new ArrayList<>();
            row.add(batchNo);                              // 管理批次
            row.add(design.getSystemId());                  // 逻辑子系统
            row.add("");                                    // 逻辑子系统英文简称
            row.add(design.getSystemId());                  // 物理子系统
            row.add("");                                    // 物理子系统英文简称
            row.add(design.getTableCode());
            row.add(design.getSchemaName());
            row.add(design.getTableEnName());
            row.add(design.getTableCnName());
            row.add("");                                    // 元数据集群名
            row.add(f.getItemCode());                       // 数据项编号
            row.add(f.getFieldEnName());                    // 字段英文名
            row.add(f.getFieldCnName());                    // 字段中文名

            // 域中文名——从数据项查
            String domainCnName = "";
            if (f.getItemCode() != null) {
                StdDataItem item = stdDataItemMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StdDataItem>()
                                .eq(StdDataItem::getItemCode, f.getItemCode()));
                if (item != null) domainCnName = item.getDomainCnName() != null ? item.getDomainCnName() : "";
            }
            row.add(domainCnName);
            row.add("");                                    // 取值范围
            row.add(f.getDataFormat());                     // 数据格式
            row.add("Y".equals(f.getIsPrimaryKey()) ? "Y" : "N");
            row.add("Y".equals(f.getIsNullable()) ? "Y" : "N");
            row.add("否");                                  // 是否为数据生成时间
            row.add(f.getSecurityLevel() != null && Integer.parseInt(f.getSecurityLevel()) >= 4 ? "是" : "否");
            row.add("");                                    // 敏感信息种类
            row.add(f.getDefaultValue());                   // 缺省值
            row.add("否");                                  // 是否有业务数据录入
            row.add("否");                                  // 是否需P9初始化
            row.add("否");                                  // 是否表业务日期
            row.add("否");                                  // 是否来源D模型
            row.add("其他原因");                             // 申请原因
            row.add(f.getSecurityLevel());                  // 安全分级
            data.add(row);
        }
        return data;
    }
}